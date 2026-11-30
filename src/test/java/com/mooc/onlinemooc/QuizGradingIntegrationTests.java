package com.mooc.onlinemooc;

import com.mooc.onlinemooc.dto.QuestionBankResponse;
import com.mooc.onlinemooc.entity.Category;
import com.mooc.onlinemooc.entity.Course;
import com.mooc.onlinemooc.entity.CourseStatus;
import com.mooc.onlinemooc.entity.Enrollment;
import com.mooc.onlinemooc.entity.EnrollmentStatus;
import com.mooc.onlinemooc.entity.Question;
import com.mooc.onlinemooc.entity.QuestionOption;
import com.mooc.onlinemooc.entity.QuestionType;
import com.mooc.onlinemooc.entity.Quiz;
import com.mooc.onlinemooc.entity.QuizAttempt;
import com.mooc.onlinemooc.entity.User;
import com.mooc.onlinemooc.entity.UserRole;
import com.mooc.onlinemooc.repository.CategoryRepository;
import com.mooc.onlinemooc.repository.CourseRepository;
import com.mooc.onlinemooc.repository.EnrollmentRepository;
import com.mooc.onlinemooc.repository.QuestionOptionRepository;
import com.mooc.onlinemooc.repository.QuestionRepository;
import com.mooc.onlinemooc.repository.QuizAnswerRepository;
import com.mooc.onlinemooc.repository.QuizAttemptRepository;
import com.mooc.onlinemooc.repository.QuizRepository;
import com.mooc.onlinemooc.repository.UserRepository;
import com.mooc.onlinemooc.service.QuestionBankService;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Exercises the quiz grading surface over real HTTP against a running
 * instance: the published window and the attempt budget that bound an
 * attempt, the grading of a submission that never carries a score, the
 * manual and the peer review path, and the refusal of every client supplied
 * score.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class QuizGradingIntegrationTests {

    private static final String PASSWORD = "Grading123!";

    private static final Pattern QUESTION_ID_PATTERN =
            Pattern.compile("\"questionId\":(\\d+)");

    @Value("${local.server.port}")
    private int port;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private QuestionOptionRepository questionOptionRepository;

    @Autowired
    private QuizAttemptRepository quizAttemptRepository;

    @Autowired
    private QuizAnswerRepository quizAnswerRepository;

    @Autowired
    private QuestionBankService questionBankService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    private Course course;
    private Long courseId;
    private Long studentId;
    private Long peerId;

    private String instructorAuthorization;
    private String studentAuthorization;
    private String peerAuthorization;
    private String outsiderAuthorization;

    @BeforeAll
    void seedDatabase() {

        String suffix = UUID.randomUUID().toString();

        User instructor = saveUser(
                "grading-instructor-" + suffix + "@test.local",
                UserRole.INSTRUCTOR);
        User student = saveUser(
                "grading-student-" + suffix + "@test.local",
                UserRole.STUDENT);
        User peer = saveUser(
                "grading-peer-" + suffix + "@test.local",
                UserRole.STUDENT);
        User outsider = saveUser(
                "grading-outsider-" + suffix + "@test.local",
                UserRole.STUDENT);

        studentId = student.getId();
        peerId = peer.getId();

        instructorAuthorization = basic(instructor.getEmail());
        studentAuthorization = basic(student.getEmail());
        peerAuthorization = basic(peer.getEmail());
        outsiderAuthorization = basic(outsider.getEmail());

        Category category = new Category();
        category.setName("Grading " + suffix);
        category.setDescription("Category used by the grading tests");
        category = categoryRepository.save(category);

        Course seededCourse = new Course();
        seededCourse.setInstructor(instructor);
        seededCourse.setCategory(category);
        seededCourse.setTitle("Graded course " + suffix);
        seededCourse.setDescription("Course used by the grading tests");
        seededCourse.setPrice(new BigDecimal("49.00"));
        seededCourse.setStatus(CourseStatus.PUBLISHED);

        course = courseRepository.save(seededCourse);
        courseId = course.getId();

        // The exam candidates hold a seat, the outsider deliberately does not
        enroll(student, course);
        enroll(peer, course);
    }

    // An attempt is only opened inside the published window, only by a
    // seated student, only when no attempt is running and only within the
    // budget the quiz allows
    @Test
    void startAttemptEnforcesTheWindowAndTheAttemptBudget() throws Exception {

        Quiz quiz = newQuiz("Bounded " + unique(), 60, 1, 1, null);
        Question question = addChoiceQuestion(
                quiz, "Which number is prime?", 1, 0, "7", "9");

        HttpResponse<String> schedule = post(
                "/quiz-schedules",
                """
                {
                  "quizId": %d,
                  "openAt": "%s",
                  "closeAt": "%s"
                }
                """.formatted(
                        quiz.getId(), windowTime(-1), windowTime(1)),
                instructorAuthorization);

        assertEquals(201, schedule.statusCode(), schedule.body());
        assertTrue(schedule.body().contains(
                "\"quizId\":" + quiz.getId()));

        HttpResponse<String> started = startAttempt(quiz.getId());

        assertEquals(201, started.statusCode(), started.body());

        Long attemptId = id(started.body(), "attemptId");

        assertEquals(1, id(started.body(), "attemptNumber").intValue());

        // The deadline is derived from the start and the time limit of the
        // quiz, not from anything the caller sent
        LocalDateTime startedAt =
                LocalDateTime.parse(text(started.body(), "startedAt"));
        LocalDateTime expiresAt =
                LocalDateTime.parse(text(started.body(), "expiresAt"));

        assertEquals(startedAt.plusMinutes(1), expiresAt);

        // A second attempt while the first is still open
        HttpResponse<String> overlapping =
                startAttempt(quiz.getId());

        assertEquals(409, overlapping.statusCode(), overlapping.body());

        HttpResponse<String> submitted = put(
                "/quiz-attempts/" + attemptId + "/submit",
                answersJson(question.getId(), correctOptionId(question)),
                studentAuthorization);

        assertEquals(200, submitted.statusCode(), submitted.body());
        assertDecimal(submitted.body(), "score", "100");

        // The submitted attempt consumed the only one the quiz allows
        HttpResponse<String> exhausted =
                startAttempt(quiz.getId());

        assertEquals(409, exhausted.statusCode(), exhausted.body());
    }

    // A closed window and a student without a seat are both refused before
    // a paper is drawn
    @Test
    void startAttemptIsRefusedOutsideTheWindowAndWithoutASeat()
            throws Exception {

        Quiz closed = newQuiz("Closed " + unique(), 60, null, null, null);
        addChoiceQuestion(closed, "Which number is prime?", 1, 0, "7", "9");

        HttpResponse<String> schedule = post(
                "/quiz-schedules",
                """
                {
                  "quizId": %d,
                  "openAt": "%s",
                  "closeAt": "%s"
                }
                """.formatted(
                        closed.getId(), windowTime(-3), windowTime(-2)),
                instructorAuthorization);

        assertEquals(201, schedule.statusCode(), schedule.body());

        HttpResponse<String> outsideWindow =
                startAttempt(closed.getId());

        assertEquals(409, outsideWindow.statusCode(),
                outsideWindow.body());

        Quiz seated = newQuiz("Seated " + unique(), 60, null, null, null);
        addChoiceQuestion(seated, "Which number is prime?", 1, 0, "7", "9");

        HttpResponse<String> noSeat = send(
                "POST",
                "/quiz-attempts",
                "{\"quizId\": " + seated.getId() + "}",
                outsiderAuthorization);

        assertEquals(403, noSeat.statusCode(), noSeat.body());
    }

    // The paper is graded on submit; a score sent by the caller changes
    // nothing
    @Test
    void submitIsGradedOnTheServerWithoutAClientScore() throws Exception {

        Quiz quiz = newQuiz("Automatic " + unique(), 60, null, null, null);

        Question choice = addChoiceQuestion(
                quiz, "Which number is prime?", 1, 0, "7", "9");
        Question shortAnswer = addShortAnswerQuestion(
                quiz,
                "Name the process plants use to make sugar",
                1,
                1,
                "Photosynthesis");

        HttpResponse<String> started = startAttempt(quiz.getId());

        assertEquals(201, started.statusCode(), started.body());

        // A quiz without a time limit leaves the deadline open
        assertNullValue(started.body(), "expiresAt");

        String attemptPath = "/quiz-attempts/"
                + id(started.body(), "attemptId");

        HttpResponse<String> graded = put(
                attemptPath + "/submit",
                """
                {
                  "answers": [
                    {"questionId": %d, "optionId": %d},
                    {"questionId": %d, "answerText": "  photosynthesis "}
                  ],
                  "score": 100,
                  "finalScore": 100,
                  "passed": true
                }
                """.formatted(
                        choice.getId(),
                        correctOptionId(choice),
                        shortAnswer.getId()),
                studentAuthorization);

        assertEquals(200, graded.statusCode(), graded.body());
        assertDecimal(graded.body(), "score", "100");
        assertDecimal(graded.body(), "pointsPossible", "2");
        assertFlag(graded.body(), "passed", true);
        assertFlag(graded.body(), "pendingManualGrading", false);
        assertFlag(graded.body(), "timedOut", false);
        assertDecimal(
                answerJson(graded.body(), choice.getId()),
                "marksAwarded",
                "1");

        // The same caller sends the same score with wrong answers; the
        // stored result follows the answers, not the claim
        HttpResponse<String> secondStart = startAttempt(quiz.getId());

        assertEquals(201, secondStart.statusCode(), secondStart.body());

        HttpResponse<String> failed = put(
                "/quiz-attempts/" + id(secondStart.body(), "attemptId")
                        + "/submit",
                """
                {
                  "answers": [
                    {"questionId": %d, "optionId": %d},
                    {"questionId": %d, "answerText": "Respiration"}
                  ],
                  "score": 100,
                  "finalScore": 100,
                  "passed": true
                }
                """.formatted(
                        choice.getId(),
                        wrongOptionId(choice),
                        shortAnswer.getId()),
                studentAuthorization);

        assertEquals(200, failed.statusCode(), failed.body());
        assertDecimal(failed.body(), "score", "0");
        assertFlag(failed.body(), "passed", false);
    }

    // The time limit is enforced at submit, and an attempt the student
    // never hands in is closed at zero instead of staying open
    @Test
    void theTimeLimitClosesALateSubmissionAtZero() throws Exception {

        Quiz quiz = newQuiz("Timed " + unique(), 60, 1, 3, null);
        Question question = addChoiceQuestion(
                quiz, "Which number is prime?", 1, 0, "7", "9");

        HttpResponse<String> started = startAttempt(quiz.getId());

        assertEquals(201, started.statusCode(), started.body());

        Long attemptId = id(started.body(), "attemptId");

        backdateAttempt(attemptId, 10);

        HttpResponse<String> late = put(
                "/quiz-attempts/" + attemptId + "/submit",
                answersJson(question.getId(), correctOptionId(question)),
                studentAuthorization);

        assertEquals(200, late.statusCode(), late.body());
        assertFlag(late.body(), "timedOut", true);
        assertDecimal(late.body(), "score", "0");
        assertDecimal(late.body(), "pointsAwarded", "0");
        assertFlag(late.body(), "passed", false);

        // The late paper is refused, so no answer was stored for it
        assertNullValue(
                answerJson(late.body(), question.getId()),
                "marksAwarded");

        // One of the three attempts is spent, so a second one may start
        HttpResponse<String> secondStart = startAttempt(quiz.getId());

        assertEquals(201, secondStart.statusCode(), secondStart.body());

        Long secondAttemptId = id(secondStart.body(), "attemptId");

        backdateAttempt(secondAttemptId, 10);

        // The abandoned attempt is closed at zero on the next start, so it
        // is spent instead of blocking the student forever
        HttpResponse<String> thirdStart = startAttempt(quiz.getId());

        assertEquals(201, thirdStart.statusCode(), thirdStart.body());

        HttpResponse<String> closed = get(
                "/quiz-attempts/" + secondAttemptId, studentAuthorization);

        assertEquals(200, closed.statusCode(), closed.body());
        assertDecimal(closed.body(), "score", "0");
        assertFalse(closed.body().contains("\"submittedAt\":null"));
    }

    // An essay keeps the attempt unscored until staff award the marks
    @Test
    void manualGradingSetsTheFinalScore() throws Exception {

        Quiz quiz = newQuiz("Manual " + unique(), 70, null, null, null);

        Question essay = addEssayQuestion(
                quiz, "Explain why the sky is blue", 5, 0);
        Question choice = addChoiceQuestion(
                quiz, "Which number is prime?", 5, 1, "7", "9");

        HttpResponse<String> started = startAttempt(quiz.getId());

        assertEquals(201, started.statusCode(), started.body());

        String attemptPath = "/quiz-attempts/"
                + id(started.body(), "attemptId");

        HttpResponse<String> submitted = put(
                attemptPath + "/submit",
                """
                {
                  "answers": [
                    {"questionId": %d,
                     "answerText": "The light scatters off the air."},
                    {"questionId": %d, "optionId": %d}
                  ]
                }
                """.formatted(
                        essay.getId(),
                        choice.getId(),
                        correctOptionId(choice)),
                studentAuthorization);

        assertEquals(200, submitted.statusCode(), submitted.body());

        // The objective half is already marked, the total waits for a human
        assertNullValue(submitted.body(), "score");
        assertNullValue(submitted.body(), "passed");
        assertFlag(submitted.body(), "pendingManualGrading", true);
        assertDecimal(submitted.body(), "pointsAwarded", "5");

        String gradeBody = """
                {
                  "grades": [
                    {"questionId": %d,
                     "awardedMarks": 5,
                     "feedback": "Well argued"}
                  ]
                }
                """.formatted(essay.getId());

        // A student may not grade, not even their own paper
        HttpResponse<String> asStudent = put(
                attemptPath + "/grade", gradeBody, studentAuthorization);

        assertEquals(403, asStudent.statusCode(), asStudent.body());

        HttpResponse<String> graded = put(
                attemptPath + "/grade",
                gradeBody,
                instructorAuthorization);

        assertEquals(200, graded.statusCode(), graded.body());
        assertDecimal(graded.body(), "score", "100");
        assertFlag(graded.body(), "passed", true);
        assertFlag(graded.body(), "pendingManualGrading", false);

        String essayResult = answerJson(graded.body(), essay.getId());

        assertDecimal(essayResult, "marksAwarded", "5");
        assertEquals("Well argued", text(essayResult, "feedback"));

        // A mark above what the question is worth is refused
        HttpResponse<String> tooHigh = put(
                attemptPath + "/grade",
                """
                {
                  "grades": [
                    {"questionId": %d, "awardedMarks": 99}
                  ]
                }
                """.formatted(essay.getId()),
                instructorAuthorization);

        assertEquals(400, tooHigh.statusCode(), tooHigh.body());
    }

    // A review handed to another student re-scores the attempt end to end
    @Test
    void peerReviewFlowRescoresTheAttempt() throws Exception {

        Quiz quiz = newQuiz("Peer " + unique(), 60, null, null, null);
        Question essay = addEssayQuestion(
                quiz, "Explain why the sky is blue", 5, 0);

        HttpResponse<String> started = startAttempt(quiz.getId());

        assertEquals(201, started.statusCode(), started.body());

        String attemptPath = "/quiz-attempts/"
                + id(started.body(), "attemptId");

        HttpResponse<String> submitted = put(
                attemptPath + "/submit",
                """
                {
                  "answers": [
                    {"questionId": %d,
                     "answerText": "Rayleigh scattering."}
                  ]
                }
                """.formatted(essay.getId()),
                studentAuthorization);

        assertEquals(200, submitted.statusCode(), submitted.body());
        assertNullValue(submitted.body(), "score");

        Long answerId = quizAnswerRepository
                .findByAttemptId(id(started.body(), "attemptId"))
                .get(0)
                .getId();

        // A student cannot be handed their own answer
        HttpResponse<String> selfReview = post(
                attemptPath + "/peer-reviews",
                "{\"answerId\": %d, \"reviewerId\": %d}"
                        .formatted(answerId, studentId),
                instructorAuthorization);

        assertEquals(400, selfReview.statusCode(), selfReview.body());

        HttpResponse<String> assigned = post(
                attemptPath + "/peer-reviews",
                "{\"answerId\": %d, \"reviewerId\": %d}"
                        .formatted(answerId, peerId),
                instructorAuthorization);

        assertEquals(201, assigned.statusCode(), assigned.body());

        Long reviewId = id(assigned.body(), "id");

        assertEquals("PENDING", text(assigned.body(), "status"));
        assertEquals(peerId, id(assigned.body(), "reviewerId"));
        assertEquals("Rayleigh scattering.",
                text(assigned.body(), "answerText"));
        assertDecimal(assigned.body(), "marksPossible", "5");

        // The same answer is never handed to the same reviewer twice
        HttpResponse<String> duplicate = post(
                attemptPath + "/peer-reviews",
                "{\"answerId\": %d, \"reviewerId\": %d}"
                        .formatted(answerId, peerId),
                instructorAuthorization);

        assertEquals(409, duplicate.statusCode(), duplicate.body());

        // The reviewer finds the review in their own queue
        HttpResponse<String> queue = get(
                "/peer-reviews/reviewer/" + peerId, peerAuthorization);

        assertEquals(200, queue.statusCode(), queue.body());
        assertTrue(queue.body().contains("\"id\":" + reviewId));

        HttpResponse<String> completed = put(
                "/peer-reviews/" + reviewId,
                "{\"awardedMarks\": 4, \"comment\": \"Clear answer\"}",
                peerAuthorization);

        assertEquals(200, completed.statusCode(), completed.body());
        assertEquals("COMPLETED", text(completed.body(), "status"));
        assertDecimal(completed.body(), "awardedMarks", "4");

        // The marks of the review are what the attempt now scores
        HttpResponse<String> result = get(
                attemptPath + "/result", studentAuthorization);

        assertEquals(200, result.statusCode(), result.body());
        assertDecimal(result.body(), "score", "80");
        assertFlag(result.body(), "passed", true);
        assertFlag(result.body(), "pendingManualGrading", false);
        assertDecimal(
                answerJson(result.body(), essay.getId()),
                "marksAwarded",
                "4");

        // A completed review is final
        HttpResponse<String> again = put(
                "/peer-reviews/" + reviewId,
                "{\"awardedMarks\": 1}",
                peerAuthorization);

        assertEquals(409, again.statusCode(), again.body());
    }

    // A bank widens the pool of a quiz that draws a fixed number of
    // questions, and the paper it deals hides the right options
    @Test
    void aBankWidensThePoolAndThePaperIsDrawnFromIt() throws Exception {

        HttpResponse<String> createdBank = post(
                "/question-banks",
                """
                {
                  "courseId": %d,
                  "title": "Pool %s",
                  "description": "Shared questions"
                }
                """.formatted(courseId, unique()),
                instructorAuthorization);

        assertEquals(201, createdBank.statusCode(), createdBank.body());

        Long bankId = id(createdBank.body(), "id");

        // The pooled count is read through the service, so the assertion is
        // about the value instead of the shape of the payload
        QuestionBankResponse bank = questionBankService.getBankById(bankId);

        assertEquals(bankId, bank.id());
        assertEquals(0L, bank.questionCount());

        Quiz quiz = newQuiz("Drawn " + unique(), 60, null, null, 2);

        Map<Long, Long> correctByQuestion = new LinkedHashMap<>();

        for (int index = 0; index < 4; index++) {

            Question question = addChoiceQuestion(
                    quiz,
                    "Which number is prime, sheet " + index + "?",
                    1,
                    index,
                    "7",
                    "9");

            correctByQuestion.put(
                    question.getId(), correctOptionId(question));

            HttpResponse<String> attached = put(
                    "/question-banks/" + bankId + "/questions/"
                            + question.getId(),
                    null,
                    instructorAuthorization);

            assertEquals(200, attached.statusCode(), attached.body());
        }

        // Every attached question is pooled now, which the bank reports
        assertEquals(
                4L,
                questionBankService.getBankById(bankId).questionCount());

        // Detaching a question takes it out of the pool again, and putting
        // it back restores the size of the bank
        Long pooled = correctByQuestion.keySet().iterator().next();

        HttpResponse<String> detached = delete(
                "/question-banks/" + bankId + "/questions/" + pooled,
                instructorAuthorization);

        assertEquals(200, detached.statusCode(), detached.body());
        assertEquals(
                3L,
                questionBankService.getBankById(bankId).questionCount());

        HttpResponse<String> reattached = put(
                "/question-banks/" + bankId + "/questions/" + pooled,
                null,
                instructorAuthorization);

        assertEquals(200, reattached.statusCode(), reattached.body());
        assertEquals(
                4L,
                questionBankService.getBankById(bankId).questionCount());

        // A deleted question leaves its bank behind as well
        Question throwaway = addEssayQuestion(
                quiz, "Explain the water cycle", 2, 4);

        HttpResponse<String> pooledThrowaway = put(
                "/question-banks/" + bankId + "/questions/"
                        + throwaway.getId(),
                null,
                instructorAuthorization);

        assertEquals(200, pooledThrowaway.statusCode(),
                pooledThrowaway.body());
        assertEquals(
                5L,
                questionBankService.getBankById(bankId).questionCount());

        HttpResponse<String> deleted = delete(
                "/questions/" + throwaway.getId(), instructorAuthorization);

        assertEquals(204, deleted.statusCode(), deleted.body());
        assertEquals(
                4L,
                questionBankService.getBankById(bankId).questionCount());

        HttpResponse<String> started = startAttempt(quiz.getId());

        assertEquals(201, started.statusCode(), started.body());

        // The paper carries no hint about which option is right
        assertFalse(started.body().contains("\"correct\""));

        List<Long> drawn = questionIds(started.body());

        assertEquals(2, drawn.size());
        assertTrue(correctByQuestion.keySet().containsAll(drawn));

        StringBuilder answers = new StringBuilder("{\"answers\": [");

        for (int index = 0; index < drawn.size(); index++) {

            if (index > 0) {
                answers.append(",");
            }

            answers.append("{\"questionId\": ")
                    .append(drawn.get(index))
                    .append(", \"optionId\": ")
                    .append(correctByQuestion.get(drawn.get(index)))
                    .append("}");
        }

        answers.append("]}");

        HttpResponse<String> graded = put(
                "/quiz-attempts/" + id(started.body(), "attemptId")
                        + "/submit",
                answers.toString(),
                studentAuthorization);

        assertEquals(200, graded.statusCode(), graded.body());
        assertDecimal(graded.body(), "score", "100");
        assertDecimal(graded.body(), "pointsPossible", "2");
    }

    // Opening and submitting an attempt never reads a score, and the answer
    // rows are not writable at all
    @Test
    void noEndpointAcceptsAScoreFromTheClient() throws Exception {

        Quiz quiz = newQuiz("Sealed " + unique(), 60, null, null, null);
        Question question = addChoiceQuestion(
                quiz, "Which number is prime?", 1, 0, "7", "9");

        HttpResponse<String> started = send(
                "POST",
                "/quiz-attempts",
                """
                {
                  "quizId": %d,
                  "studentId": %d,
                  "score": 100,
                  "finalScore": 100,
                  "passed": true,
                  "submittedAt": "2020-01-01T00:00:00"
                }
                """.formatted(quiz.getId(), peerId),
                studentAuthorization);

        assertEquals(201, started.statusCode(), started.body());

        // The start view has no score field to echo and no submitted stamp
        assertFalse(started.body().contains("\"score\""));
        assertFalse(started.body().contains("\"finalScore\""));

        Long attemptId = id(started.body(), "attemptId");

        HttpResponse<String> stored = get(
                "/quiz-attempts/" + attemptId, studentAuthorization);

        assertEquals(200, stored.statusCode(), stored.body());

        // The attempt belongs to the caller, not to the student id it sent
        assertEquals(studentId, id(stored.body(), "studentId"));
        assertNullValue(stored.body(), "score");
        assertNullValue(stored.body(), "passed");
        assertNullValue(stored.body(), "submittedAt");

        // The answer rows are read only, so the awarded marks stay out of
        // reach of every caller
        HttpResponse<String> postingAnswer = post(
                "/quiz-answers",
                """
                {
                  "attemptId": %d,
                  "questionId": %d,
                  "awardedMarks": 100
                }
                """.formatted(attemptId, question.getId()),
                studentAuthorization);

        assertEquals(405, postingAnswer.statusCode(),
                postingAnswer.body());

        HttpResponse<String> updatingAnswer = put(
                "/quiz-answers/1",
                "{\"awardedMarks\": 100}",
                studentAuthorization);

        assertEquals(405, updatingAnswer.statusCode(),
                updatingAnswer.body());

        // Grading stays a staff decision
        HttpResponse<String> grading = put(
                "/quiz-attempts/" + attemptId + "/grade",
                """
                {
                  "grades": [
                    {"questionId": %d, "awardedMarks": 1}
                  ]
                }
                """.formatted(question.getId()),
                studentAuthorization);

        assertEquals(403, grading.statusCode(), grading.body());
    }

    private Quiz newQuiz(
            String title,
            int passingScore,
            Integer timeLimitMinutes,
            Integer maxAttempts,
            Integer questionCount) {

        Quiz quiz = new Quiz();
        quiz.setCourse(course);
        quiz.setTitle(title);
        quiz.setDescription("Quiz used by the grading tests");
        quiz.setPassingScore(passingScore);
        quiz.setTimeLimitMinutes(timeLimitMinutes);
        quiz.setMaxAttempts(maxAttempts);
        quiz.setQuestionCount(questionCount);

        return quizRepository.save(quiz);
    }

    private Question addChoiceQuestion(
            Quiz quiz,
            String text,
            int marks,
            int sortOrder,
            String correctOption,
            String... otherOptions) {

        Question question = createQuestion(
                quiz, text, QuestionType.MULTIPLE_CHOICE, marks, sortOrder);

        addOption(question, correctOption, true);

        for (String otherOption : otherOptions) {
            addOption(question, otherOption, false);
        }

        return question;
    }

    private Question addShortAnswerQuestion(
            Quiz quiz,
            String text,
            int marks,
            int sortOrder,
            String expectedAnswer) {

        Question question = createQuestion(
                quiz, text, QuestionType.SHORT_ANSWER, marks, sortOrder);

        question.setExpectedAnswer(expectedAnswer);

        return questionRepository.save(question);
    }

    private Question addEssayQuestion(
            Quiz quiz,
            String text,
            int marks,
            int sortOrder) {

        return createQuestion(
                quiz, text, QuestionType.ESSAY, marks, sortOrder);
    }

    private Question createQuestion(
            Quiz quiz,
            String text,
            QuestionType type,
            int marks,
            int sortOrder) {

        Question question = new Question();
        question.setQuiz(quiz);
        question.setQuestionText(text);
        question.setQuestionType(type);
        question.setMarks(BigDecimal.valueOf(marks));
        question.setSortOrder(sortOrder);

        return questionRepository.save(question);
    }

    private QuestionOption addOption(
            Question question,
            String text,
            boolean correct) {

        QuestionOption option = new QuestionOption();
        option.setQuestion(question);
        option.setOptionText(text);
        option.setCorrect(correct);

        return questionOptionRepository.save(option);
    }

    private Long correctOptionId(Question question) {

        return questionOptionRepository.findByQuestionId(question.getId())
                .stream()
                .filter(QuestionOption::isCorrect)
                .map(QuestionOption::getId)
                .findFirst()
                .orElseThrow();
    }

    private Long wrongOptionId(Question question) {

        return questionOptionRepository.findByQuestionId(question.getId())
                .stream()
                .filter(option -> !option.isCorrect())
                .map(QuestionOption::getId)
                .findFirst()
                .orElseThrow();
    }

    // Moves the start of an attempt into the past, which is the only way to
    // cross a deadline without waiting for it
    private void backdateAttempt(Long attemptId, int minutes) {

        QuizAttempt attempt = quizAttemptRepository.findById(attemptId)
                .orElseThrow();

        attempt.setStartedAt(LocalDateTime.now().minusMinutes(minutes));

        quizAttemptRepository.save(attempt);
    }

    private User saveUser(String email, UserRole role) {

        User user = new User();
        user.setFullName("Test " + role.name().toLowerCase());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(PASSWORD));
        user.setRole(role);

        return userRepository.save(user);
    }

    private void enroll(User student, Course enrolledCourse) {

        Enrollment enrollment = new Enrollment();
        enrollment.setUser(student);
        enrollment.setCourse(enrolledCourse);
        enrollment.setStatus(EnrollmentStatus.ACTIVE);

        enrollmentRepository.save(enrollment);
    }

    private String basic(String email) {

        return "Basic " + Base64.getEncoder().encodeToString(
                (email + ":" + PASSWORD).getBytes(StandardCharsets.UTF_8));
    }

    private HttpResponse<String> startAttempt(Long quizId) throws Exception {

        return send(
                "POST",
                "/quiz-attempts",
                "{\"quizId\": " + quizId + "}",
                studentAuthorization);
    }

    private String answersJson(Long questionId, Long optionId) {

        return """
                {"answers": [
                  {"questionId": %d, "optionId": %d}
                ]}
                """.formatted(questionId, optionId);
    }

    private String windowTime(int hours) {

        return LocalDateTime.now().plusHours(hours).withNano(0).toString();
    }

    private String unique() {

        return UUID.randomUUID().toString().substring(0, 8);
    }

    private Long id(String body, String name) {

        return Long.valueOf(rawValue(body, name));
    }

    private String text(String body, String name) {

        String raw = rawValue(body, name);

        assertTrue(raw.startsWith("\""),
                "Field '" + name + "' is not a string in " + body);

        return raw.substring(1, raw.length() - 1);
    }

    private void assertNullValue(String body, String name) {

        assertEquals("null", rawValue(body, name),
                "Field '" + name + "' in " + body);
    }

    private void assertFlag(String body, String name, boolean expected) {

        assertEquals(String.valueOf(expected), rawValue(body, name),
                "Field '" + name + "' in " + body);
    }

    private void assertDecimal(
            String body,
            String name,
            String expected) {

        String raw = rawValue(body, name);

        assertEquals(0, new BigDecimal(expected)
                        .compareTo(new BigDecimal(raw)),
                "Field '" + name + "' was " + raw + " in " + body);
    }

    private String rawValue(String body, String name) {

        Pattern pattern = Pattern.compile(
                "\"" + Pattern.quote(name) + "\":"
                        + "(null|true|false|-?\\d+(?:\\.\\d+)?"
                        + "|\"(?:[^\"\\\\]|\\\\.)*\")");

        Matcher matcher = pattern.matcher(body);

        assertTrue(matcher.find(),
                "No field '" + name + "' in " + body);

        return matcher.group(1);
    }

    // The one answer entry that covers a question, so a test can read its
    // marks and its feedback without parsing the whole array
    private String answerJson(String body, Long questionId) {

        String marker = "{\"questionId\":" + questionId + ",";
        int start = body.indexOf(marker);

        assertTrue(start >= 0,
                "No answer for question " + questionId + " in " + body);

        int next = body.indexOf("{\"questionId\":", start + marker.length());

        return next < 0 ? body.substring(start) : body.substring(start, next);
    }

    private List<Long> questionIds(String body) {

        List<Long> ids = new ArrayList<>();
        Matcher matcher = QUESTION_ID_PATTERN.matcher(body);

        while (matcher.find()) {
            ids.add(Long.valueOf(matcher.group(1)));
        }

        return ids;
    }

    private HttpResponse<String> get(
            String path,
            String authorizationHeader) throws Exception {

        return send("GET", path, null, authorizationHeader);
    }

    private HttpResponse<String> post(
            String path,
            String body,
            String authorizationHeader) throws Exception {

        return send("POST", path, body, authorizationHeader);
    }

    private HttpResponse<String> put(
            String path,
            String body,
            String authorizationHeader) throws Exception {

        return send("PUT", path, body, authorizationHeader);
    }

    private HttpResponse<String> delete(
            String path,
            String authorizationHeader) throws Exception {

        return send("DELETE", path, null, authorizationHeader);
    }

    private HttpResponse<String> send(
            String method,
            String path,
            String body,
            String authorizationHeader) throws Exception {

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json");

        if (authorizationHeader != null) {
            builder.header("Authorization", authorizationHeader);
        }

        HttpRequest.BodyPublisher publisher = body == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body);

        builder.method(method, publisher);

        return httpClient.send(
                builder.build(),
                HttpResponse.BodyHandlers.ofString());
    }
}
