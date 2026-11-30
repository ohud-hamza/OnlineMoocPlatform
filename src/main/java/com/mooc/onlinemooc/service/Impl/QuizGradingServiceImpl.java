package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.dto.PeerReviewRequest;
import com.mooc.onlinemooc.dto.PeerReviewResponse;
import com.mooc.onlinemooc.dto.PeerReviewSubmitRequest;
import com.mooc.onlinemooc.dto.QuizAnswerGrade;
import com.mooc.onlinemooc.dto.QuizAnswerResult;
import com.mooc.onlinemooc.dto.QuizAnswerSubmission;
import com.mooc.onlinemooc.dto.QuizAttemptGradeRequest;
import com.mooc.onlinemooc.dto.QuizAttemptResultResponse;
import com.mooc.onlinemooc.dto.QuizAttemptStartRequest;
import com.mooc.onlinemooc.dto.QuizAttemptStartResponse;
import com.mooc.onlinemooc.dto.QuizAttemptSubmitRequest;
import com.mooc.onlinemooc.dto.QuizOptionView;
import com.mooc.onlinemooc.dto.QuizQuestionView;
import com.mooc.onlinemooc.entity.EnrollmentStatus;
import com.mooc.onlinemooc.entity.PeerReview;
import com.mooc.onlinemooc.entity.PeerReviewStatus;
import com.mooc.onlinemooc.entity.Question;
import com.mooc.onlinemooc.entity.QuestionBank;
import com.mooc.onlinemooc.entity.QuestionOption;
import com.mooc.onlinemooc.entity.Quiz;
import com.mooc.onlinemooc.entity.QuizAnswer;
import com.mooc.onlinemooc.entity.QuizAttempt;
import com.mooc.onlinemooc.entity.QuizSchedule;
import com.mooc.onlinemooc.entity.User;
import com.mooc.onlinemooc.entity.UserRole;
import com.mooc.onlinemooc.exception.ConflictException;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.EnrollmentRepository;
import com.mooc.onlinemooc.repository.PeerReviewRepository;
import com.mooc.onlinemooc.repository.QuestionOptionRepository;
import com.mooc.onlinemooc.repository.QuestionRepository;
import com.mooc.onlinemooc.repository.QuizAnswerRepository;
import com.mooc.onlinemooc.repository.QuizAttemptRepository;
import com.mooc.onlinemooc.repository.QuizRepository;
import com.mooc.onlinemooc.repository.QuizScheduleRepository;
import com.mooc.onlinemooc.repository.UserRepository;
import com.mooc.onlinemooc.service.AuditLogService;
import com.mooc.onlinemooc.service.QuizGradingService;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Server side grading of quiz attempts.
 *
 * <p>An attempt is opened against the published window, the seat of the
 * student and the attempt budget the quiz allows; the paper is drawn once and
 * its question ids are fixed on the attempt, so grading never depends on a
 * later re-shuffle or on the quiz being edited.</p>
 *
 * <p>Objective questions are graded on submit, a short answer is graded
 * automatically when the question carries a reference answer, and an essay
 * waits for an instructor or for peer reviews. The caller only ever sends
 * answers: the score, the pass flag and the awarded marks are all derived
 * here.</p>
 */
@Service
@Transactional
public class QuizGradingServiceImpl implements QuizGradingService {

    // A submit that crosses the deadline by less than this is still accepted,
    // which absorbs the latency of a slow connection
    private static final long GRACE_SECONDS = 30;

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private static final BigDecimal ZERO_MARKS =
            BigDecimal.ZERO.setScale(2);

    private final QuizRepository quizRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final QuizAnswerRepository quizAnswerRepository;
    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository questionOptionRepository;
    private final QuizScheduleRepository quizScheduleRepository;
    private final PeerReviewRepository peerReviewRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public QuizGradingServiceImpl(
            QuizRepository quizRepository,
            QuizAttemptRepository quizAttemptRepository,
            QuizAnswerRepository quizAnswerRepository,
            QuestionRepository questionRepository,
            QuestionOptionRepository questionOptionRepository,
            QuizScheduleRepository quizScheduleRepository,
            PeerReviewRepository peerReviewRepository,
            EnrollmentRepository enrollmentRepository,
            UserRepository userRepository,
            AuditLogService auditLogService) {
        this.quizRepository = quizRepository;
        this.quizAttemptRepository = quizAttemptRepository;
        this.quizAnswerRepository = quizAnswerRepository;
        this.questionRepository = questionRepository;
        this.questionOptionRepository = questionOptionRepository;
        this.quizScheduleRepository = quizScheduleRepository;
        this.peerReviewRepository = peerReviewRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    // Open an attempt: validate the window, the seat and the budget, then
    // deal a shuffled paper and fix it on the attempt
    @Override
    public QuizAttemptStartResponse startAttempt(
            QuizAttemptStartRequest request) {
        if (request == null || request.quizId() == null) {
            throw new IllegalArgumentException("A quiz id is required");
        }

        Quiz quiz = getQuiz(request.quizId());
        User student = currentUser();

        requireOpenWindow(quiz);
        requireSeat(quiz, student);
        closeExpiredAttempts(quiz, student);
        requireAttemptBudget(quiz, student);
        requireNoOpenAttempt(quiz, student);

        List<Question> paper = drawPaper(quiz);

        if (paper.isEmpty()) {
            throw new ConflictException(
                    "The quiz has no question to attempt: "
                            + quiz.getId());
        }

        QuizAttempt attempt = new QuizAttempt();
        attempt.setQuiz(quiz);
        attempt.setStudent(student);
        attempt.setStartedAt(LocalDateTime.now());
        attempt.setAssignedQuestionIds(joinQuestionIds(paper));

        QuizAttempt savedAttempt = quizAttemptRepository.save(attempt);

        auditLogService.record(
                "QUIZ_ATTEMPT_STARTED",
                "QuizAttempt",
                savedAttempt.getId(),
                "quiz=" + quiz.getId()
                        + ", student=" + student.getId()
                        + ", questions=" + paper.size()
                        + ", startedAt=" + savedAttempt.getStartedAt());

        long attemptNumber = quizAttemptRepository
                .countByQuizIdAndStudentId(
                        quiz.getId(), student.getId());

        return new QuizAttemptStartResponse(
                savedAttempt.getId(),
                quiz.getId(),
                quiz.getTitle(),
                attemptNumber,
                savedAttempt.getStartedAt(),
                deadlineOf(savedAttempt),
                buildPaper(savedAttempt, paper));
    }

    // Grade a submitted paper. The body carries answers only; a paper that
    // arrives after the deadline plus the grace period is closed at zero
    @Override
    public QuizAttemptResultResponse submitAttempt(
            Long attemptId,
            QuizAttemptSubmitRequest request) {
        QuizAttempt attempt = getAttempt(attemptId);
        User actor = currentUser();

        requireOwnerOrAdministrator(attempt, actor);

        if (attempt.getSubmittedAt() != null) {
            throw new ConflictException(
                    "The attempt was already submitted: " + attemptId);
        }

        List<Question> paper = paperOf(attempt);

        if (paper.isEmpty()) {
            throw new ConflictException(
                    "The attempt has no question to grade: " + attemptId);
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime deadline = deadlineOf(attempt);

        if (deadline != null
                && now.isAfter(deadline.plusSeconds(GRACE_SECONDS))) {
            return closeAsTimedOut(attempt, paper, deadline);
        }

        Map<Long, QuizAnswerSubmission> submissions =
                submissionsOf(paper, request);

        quizAnswerRepository.deleteByAttemptId(attemptId);

        List<QuizAnswer> answers = new ArrayList<>();

        for (Question question : paper) {
            QuizAnswerSubmission submission =
                    submissions.get(question.getId());

            // An unanswered question simply scores nothing
            if (submission == null) {
                continue;
            }

            QuizAnswer answer = new QuizAnswer();
            answer.setAttempt(attempt);
            answer.setQuestion(question);
            answer.setAnswerText(submission.answerText());
            answer.setAwardedMarks(autoGrade(question, submission));

            answers.add(quizAnswerRepository.save(answer));
        }

        attempt.setSubmittedAt(now);

        return finalizeAttempt(
                attempt,
                paper,
                answers,
                false,
                "QUIZ_ATTEMPT_SUBMITTED");
    }

    // The stored paper and its awarded marks, as the student and the
    // instructor see them after the attempt
    @Override
    @Transactional(readOnly = true)
    public QuizAttemptResultResponse getAttemptResult(Long attemptId) {
        QuizAttempt attempt = getAttempt(attemptId);

        requireOwnerOrStaff(attempt, currentUser());

        List<Question> paper = paperOf(attempt);
        List<QuizAnswer> answers =
                quizAnswerRepository.findByAttemptId(attemptId);

        return toResult(attempt, paper, answers, false);
    }

    // Award the marks of the written answers. The score is recomputed only
    // once every answer of the paper carries a mark
    @Override
    public QuizAttemptResultResponse gradeManually(
            Long attemptId,
            QuizAttemptGradeRequest request) {
        QuizAttempt attempt = getAttempt(attemptId);

        if (attempt.getSubmittedAt() == null) {
            throw new ConflictException(
                    "The attempt has not been submitted yet: " + attemptId);
        }

        if (request == null
                || request.grades() == null
                || request.grades().isEmpty()) {
            throw new IllegalArgumentException("No grade to apply");
        }

        List<Question> paper = paperOf(attempt);

        Map<Long, Question> questionsById = new HashMap<>();

        for (Question question : paper) {
            questionsById.put(question.getId(), question);
        }

        Map<Long, QuizAnswer> answersByQuestion = new HashMap<>();

        for (QuizAnswer answer : quizAnswerRepository
                .findByAttemptId(attemptId)) {
            answersByQuestion.put(answer.getQuestion().getId(), answer);
        }

        for (QuizAnswerGrade grade : request.grades()) {
            if (grade == null || grade.questionId() == null) {
                throw new IllegalArgumentException(
                        "Every grade needs a question id");
            }

            Question question = questionsById.get(grade.questionId());

            if (question == null) {
                throw new IllegalArgumentException(
                        "The question is not part of this attempt: "
                                + grade.questionId());
            }

            QuizAnswer answer = answersByQuestion.get(question.getId());

            if (answer == null) {
                throw new IllegalArgumentException(
                        "The question was not answered: "
                                + question.getId());
            }

            answer.setAwardedMarks(
                    requireMarksWithin(question, grade.awardedMarks()));
            answer.setFeedback(grade.feedback());
            quizAnswerRepository.save(answer);
        }

        List<QuizAnswer> answers =
                new ArrayList<>(answersByQuestion.values());

        return finalizeAttempt(
                attempt,
                paper,
                answers,
                false,
                "QUIZ_ATTEMPT_GRADED_MANUALLY");
    }

    // Hand one written answer to another student
    @Override
    public PeerReviewResponse assignPeerReview(
            Long attemptId,
            PeerReviewRequest request) {
        if (request == null
                || request.answerId() == null
                || request.reviewerId() == null) {
            throw new IllegalArgumentException(
                    "An answer id and a reviewer id are required");
        }

        QuizAttempt attempt = getAttempt(attemptId);

        if (attempt.getSubmittedAt() == null) {
            throw new ConflictException(
                    "The attempt has not been submitted yet: " + attemptId);
        }

        QuizAnswer answer = quizAnswerRepository
                .findById(request.answerId())
                .orElseThrow(() -> new NotFoundException(
                        "Quiz answer not found: " + request.answerId()));

        if (!answer.getAttempt().getId().equals(attemptId)) {
            throw new IllegalArgumentException(
                    "The answer " + answer.getId()
                            + " does not belong to attempt " + attemptId);
        }

        User reviewer = getUser(request.reviewerId());

        if (reviewer.getId().equals(attempt.getStudent().getId())) {
            throw new IllegalArgumentException(
                    "A student cannot review their own answer");
        }

        if (peerReviewRepository.existsByAnswerIdAndReviewerId(
                answer.getId(), reviewer.getId())) {
            throw new ConflictException(
                    "The answer is already assigned to reviewer "
                            + reviewer.getId());
        }

        PeerReview review = new PeerReview();
        review.setAnswer(answer);
        review.setReviewer(reviewer);

        PeerReview savedReview = peerReviewRepository.save(review);

        auditLogService.record(
                "PEER_REVIEW_ASSIGNED",
                "PeerReview",
                savedReview.getId(),
                "answer=" + answer.getId()
                        + ", attempt=" + attemptId
                        + ", reviewer=" + reviewer.getId());

        return toResponse(savedReview);
    }

    // The queue of one reviewer; a student only reads their own
    @Override
    @Transactional(readOnly = true)
    public List<PeerReviewResponse> getPeerReviewsForReviewer(
            Long reviewerId) {
        if (reviewerId == null) {
            throw new IllegalArgumentException("A reviewer id is required");
        }

        User actor = currentUser();

        if (actor.getRole() == UserRole.STUDENT
                && !actor.getId().equals(reviewerId)) {
            throw new AccessDeniedException(
                    "Another reviewer's queue is not readable: "
                            + reviewerId);
        }

        getUser(reviewerId);

        return peerReviewRepository
                .findByReviewerIdOrderByAssignedAtDesc(reviewerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Complete a peer review. The answer and the attempt are re-scored from
    // the average of the completed reviews
    @Override
    public PeerReviewResponse submitPeerReview(
            Long reviewId,
            PeerReviewSubmitRequest request) {
        PeerReview review = peerReviewRepository.findById(reviewId)
                .orElseThrow(() -> new NotFoundException(
                        "Peer review not found: " + reviewId));

        if (review.getStatus() == PeerReviewStatus.COMPLETED) {
            throw new ConflictException(
                    "The peer review was already completed: " + reviewId);
        }

        User actor = currentUser();

        if (actor.getRole() != UserRole.ADMIN
                && !review.getReviewer().getId().equals(actor.getId())) {
            throw new AccessDeniedException(
                    "The review is assigned to another reviewer: "
                            + reviewId);
        }

        if (request == null) {
            throw new IllegalArgumentException("An awarded mark is required");
        }

        Question question = review.getAnswer().getQuestion();

        review.setAwardedMarks(
                requireMarksWithin(question, request.awardedMarks()));
        review.setComment(request.comment());
        review.setStatus(PeerReviewStatus.COMPLETED);
        review.setCompletedAt(LocalDateTime.now());

        PeerReview savedReview = peerReviewRepository.save(review);

        QuizAnswer answer = savedReview.getAnswer();

        applyPeerMarks(answer);

        QuizAttempt attempt = answer.getAttempt();
        List<Question> paper = paperOf(attempt);
        List<QuizAnswer> answers =
                quizAnswerRepository.findByAttemptId(attempt.getId());

        finalizeAttempt(
                attempt,
                paper,
                answers,
                false,
                "QUIZ_ATTEMPT_GRADED_BY_PEER");

        auditLogService.record(
                "PEER_REVIEW_COMPLETED",
                "PeerReview",
                savedReview.getId(),
                "answer=" + answer.getId()
                        + ", reviewer=" + savedReview.getReviewer().getId()
                        + ", marks=" + savedReview.getAwardedMarks());

        return toResponse(savedReview);
    }

    // The window is only enforced once one is published
    private void requireOpenWindow(Quiz quiz) {
        List<QuizSchedule> windows = quizScheduleRepository
                .findByQuizIdOrderByOpenAtAsc(quiz.getId());

        if (windows.isEmpty()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        boolean open = windows.stream().anyMatch(window ->
                !now.isBefore(window.getOpenAt())
                        && !now.isAfter(window.getCloseAt()));

        if (!open) {
            throw new ConflictException(
                    "The quiz is not open for attempts: " + quiz.getId());
        }
    }

    // Only a seated student may attempt a quiz; staff preview it instead
    private void requireSeat(Quiz quiz, User student) {
        if (isStaff(student)) {
            return;
        }

        Long courseId = quiz.getCourse().getId();

        boolean enrolled = enrollmentRepository
                .existsByUserIdAndCourseIdAndStatusIn(
                        student.getId(),
                        courseId,
                        List.of(
                                EnrollmentStatus.ACTIVE,
                                EnrollmentStatus.COMPLETED));

        if (!enrolled) {
            throw new AccessDeniedException(
                    "The student is not enrolled in the course: "
                            + courseId);
        }
    }

    // An attempt left open past its deadline still used up one of the
    // allowed attempts and scores nothing
    private void closeExpiredAttempts(Quiz quiz, User student) {
        List<QuizAttempt> openAttempts = quizAttemptRepository
                .findByQuizIdAndStudentIdAndSubmittedAtIsNull(
                        quiz.getId(), student.getId());

        for (QuizAttempt openAttempt : openAttempts) {
            LocalDateTime deadline = deadlineOf(openAttempt);

            if (deadline == null
                    || !LocalDateTime.now()
                            .isAfter(deadline.plusSeconds(GRACE_SECONDS))) {
                continue;
            }

            openAttempt.setSubmittedAt(deadline);
            openAttempt.setScore(ZERO_MARKS);
            openAttempt.setPassed(false);

            quizAttemptRepository.save(openAttempt);

            auditLogService.record(
                    "QUIZ_ATTEMPT_EXPIRED",
                    "QuizAttempt",
                    openAttempt.getId(),
                    "quiz=" + quiz.getId()
                            + ", student=" + student.getId()
                            + ", deadline=" + deadline
                            + ", score=0");
        }
    }

    // A null budget means the quiz allows any number of attempts
    private void requireAttemptBudget(Quiz quiz, User student) {
        Integer maxAttempts = quiz.getMaxAttempts();

        if (maxAttempts == null || maxAttempts < 1) {
            return;
        }

        long used = quizAttemptRepository
                .countByQuizIdAndStudentIdAndSubmittedAtIsNotNull(
                        quiz.getId(), student.getId());

        if (used >= maxAttempts) {
            throw new ConflictException(
                    "The maximum number of attempts was reached for quiz "
                            + quiz.getId() + ": "
                            + used + "/" + maxAttempts);
        }
    }

    private void requireNoOpenAttempt(Quiz quiz, User student) {
        quizAttemptRepository
                .findFirstByQuizIdAndStudentIdAndSubmittedAtIsNull(
                        quiz.getId(), student.getId())
                .ifPresent(openAttempt -> {
                    throw new ConflictException(
                            "An attempt is already in progress: "
                                    + openAttempt.getId());
                });
    }

    // The paper is drawn from the questions the quiz owns; a quiz that draws
    // a fixed number of them widens the pool to the bank its questions share
    private List<Question> drawPaper(Quiz quiz) {
        List<Question> own = questionRepository
                .findByQuizIdOrderBySortOrderAsc(quiz.getId());

        List<Question> pool = own;
        Integer count = quiz.getQuestionCount();

        if (count != null && count > 0) {
            QuestionBank shared = sharedBank(own);

            if (shared != null) {
                pool = questionRepository
                        .findByQuestionBankIdOrderBySortOrderAsc(
                                shared.getId());
            }
        }

        List<Question> paper = new ArrayList<>(pool);
        Collections.shuffle(paper);

        if (count != null && count > 0 && paper.size() > count) {
            return new ArrayList<>(paper.subList(0, count));
        }

        return paper;
    }

    // A bank only widens the pool when every question of the quiz is shared
    // through the same one, so a paper never mixes unrelated courses
    private QuestionBank sharedBank(List<Question> questions) {
        QuestionBank bank = null;

        for (Question question : questions) {
            QuestionBank questionBank = question.getQuestionBank();

            if (questionBank == null) {
                return null;
            }

            if (bank == null) {
                bank = questionBank;
                continue;
            }

            if (!bank.getId().equals(questionBank.getId())) {
                return null;
            }
        }

        return bank;
    }

    // Same attempt and same question always yield the same option order, so a
    // reloaded paper matches the one handed out at start
    private List<QuizQuestionView> buildPaper(
            QuizAttempt attempt,
            List<Question> paper) {
        List<QuizQuestionView> views = new ArrayList<>();

        for (Question question : paper) {
            List<QuizOptionView> options = questionOptionRepository
                    .findByQuestionId(question.getId())
                    .stream()
                    .map(option -> new QuizOptionView(
                            option.getId(),
                            option.getOptionText()))
                    .collect(Collectors.toCollection(ArrayList::new));

            Collections.shuffle(options, new Random(
                    attempt.getId() * 31 + question.getId()));

            views.add(new QuizQuestionView(
                    question.getId(),
                    question.getQuestionText(),
                    question.getQuestionType(),
                    question.getMarks(),
                    options));
        }

        return views;
    }

    // The paper fixed at start; a quiz question removed since then is skipped
    private List<Question> paperOf(QuizAttempt attempt) {
        List<Long> ids = parseIds(attempt.getAssignedQuestionIds());

        if (ids.isEmpty()) {
            return questionRepository
                    .findByQuizIdOrderBySortOrderAsc(
                            attempt.getQuiz().getId());
        }

        Map<Long, Question> byId = new HashMap<>();

        for (Question question : questionRepository.findAllById(ids)) {
            byId.put(question.getId(), question);
        }

        List<Question> paper = new ArrayList<>();

        for (Long id : ids) {
            Question question = byId.get(id);

            if (question != null) {
                paper.add(question);
            }
        }

        return paper;
    }

    private Map<Long, QuizAnswerSubmission> submissionsOf(
            List<Question> paper,
            QuizAttemptSubmitRequest request) {
        Map<Long, QuizAnswerSubmission> submissions =
                new LinkedHashMap<>();

        if (request == null || request.answers() == null) {
            return submissions;
        }

        Set<Long> paperIds = paper.stream()
                .map(Question::getId)
                .collect(Collectors.toSet());

        for (QuizAnswerSubmission submission : request.answers()) {
            if (submission == null || submission.questionId() == null) {
                throw new IllegalArgumentException(
                        "Every answer needs a question id");
            }

            if (!paperIds.contains(submission.questionId())) {
                throw new IllegalArgumentException(
                        "The question is not part of this attempt: "
                                + submission.questionId());
            }

            if (submissions.put(
                    submission.questionId(), submission) != null) {
                throw new IllegalArgumentException(
                        "The question was answered twice: "
                                + submission.questionId());
            }
        }

        return submissions;
    }

    // An objective question is graded from the option, a short answer from
    // its reference text; a null means a human still has to read it
    private BigDecimal autoGrade(
            Question question,
            QuizAnswerSubmission submission) {
        switch (question.getQuestionType()) {
            case MULTIPLE_CHOICE:
            case TRUE_FALSE:
                return gradeOption(question, submission);
            case SHORT_ANSWER:
                return gradeShortAnswer(question, submission);
            case ESSAY:
                return null;
            default:
                throw new IllegalStateException(
                        "Unsupported question type: "
                                + question.getQuestionType());
        }
    }

    private BigDecimal gradeOption(
            Question question,
            QuizAnswerSubmission submission) {
        if (submission.optionId() == null) {
            throw new IllegalArgumentException(
                    "An option id is required for question "
                            + question.getId());
        }

        QuestionOption option = questionOptionRepository
                .findById(submission.optionId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Option not found for question "
                                + question.getId() + ": "
                                + submission.optionId()));

        if (!option.getQuestion().getId().equals(question.getId())) {
            throw new IllegalArgumentException(
                    "The option " + option.getId()
                            + " does not belong to question "
                            + question.getId());
        }

        return option.isCorrect()
                ? marks(question)
                : ZERO_MARKS;
    }

    private BigDecimal gradeShortAnswer(
            Question question,
            QuizAnswerSubmission submission) {
        String expected = question.getExpectedAnswer();

        // Without a reference answer the question falls to the manual queue
        if (expected == null || expected.isBlank()) {
            return null;
        }

        String given = submission.answerText();

        if (given == null || given.isBlank()) {
            return ZERO_MARKS;
        }

        return normalize(given).equals(normalize(expected))
                ? marks(question)
                : ZERO_MARKS;
    }

    private String normalize(String value) {
        return value.trim()
                .replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);
    }

    // A late submit is refused and the attempt closes at the deadline with
    // zero marks, so the attempt is spent instead of staying open forever
    private QuizAttemptResultResponse closeAsTimedOut(
            QuizAttempt attempt,
            List<Question> paper,
            LocalDateTime deadline) {
        attempt.setSubmittedAt(deadline);
        attempt.setScore(ZERO_MARKS);
        attempt.setPassed(false);

        List<QuizAnswer> answers =
                quizAnswerRepository.findByAttemptId(attempt.getId());

        for (QuizAnswer answer : answers) {
            answer.setAwardedMarks(ZERO_MARKS);
            quizAnswerRepository.save(answer);
        }

        quizAttemptRepository.save(attempt);

        auditLogService.record(
                "QUIZ_ATTEMPT_TIMED_OUT",
                "QuizAttempt",
                attempt.getId(),
                "quiz=" + attempt.getQuiz().getId()
                        + ", student=" + attempt.getStudent().getId()
                        + ", deadline=" + deadline
                        + ", score=0, submitted answers refused");

        return toResult(attempt, paper, answers, true);
    }

    // The score is a percentage of the marks of the paper and is only
    // written once nothing waits for a human or a peer
    private QuizAttemptResultResponse finalizeAttempt(
            QuizAttempt attempt,
            List<Question> paper,
            List<QuizAnswer> answers,
            boolean timedOut,
            String auditAction) {
        boolean pending = answers.stream()
                .anyMatch(answer -> answer.getAwardedMarks() == null);

        if (pending) {
            attempt.setScore(null);
            attempt.setPassed(null);
        } else {
            BigDecimal score = percentage(
                    totalAwarded(answers),
                    totalPossible(paper));

            attempt.setScore(score);
            attempt.setPassed(score.compareTo(
                    BigDecimal.valueOf(passingScore(attempt))) >= 0);
        }

        QuizAttempt savedAttempt = quizAttemptRepository.save(attempt);

        auditLogService.record(
                auditAction,
                "QuizAttempt",
                savedAttempt.getId(),
                "quiz=" + attempt.getQuiz().getId()
                        + ", student=" + attempt.getStudent().getId()
                        + ", score=" + savedAttempt.getScore()
                        + ", passed=" + savedAttempt.getPassed()
                        + ", pendingManualGrading=" + pending);

        return toResult(savedAttempt, paper, answers, timedOut);
    }

    private QuizAttemptResultResponse toResult(
            QuizAttempt attempt,
            List<Question> paper,
            List<QuizAnswer> answers,
            boolean timedOut) {
        Map<Long, QuizAnswer> answersByQuestion = new HashMap<>();

        for (QuizAnswer answer : answers) {
            answersByQuestion.put(answer.getQuestion().getId(), answer);
        }

        boolean submitted = attempt.getSubmittedAt() != null;

        List<QuizAnswerResult> results = new ArrayList<>();

        for (Question question : paper) {
            QuizAnswer answer = answersByQuestion.get(question.getId());

            BigDecimal awarded =
                    answer == null ? null : answer.getAwardedMarks();

            boolean questionPending =
                    submitted && answer != null && awarded == null;

            boolean correct = awarded != null
                    && awarded.compareTo(marks(question)) == 0;

            results.add(new QuizAnswerResult(
                    question.getId(),
                    question.getQuestionText(),
                    question.getMarks(),
                    awarded,
                    correct,
                    questionPending,
                    answer == null ? null : answer.getFeedback()));
        }

        return new QuizAttemptResultResponse(
                attempt.getId(),
                attempt.getQuiz().getId(),
                attempt.getQuiz().getTitle(),
                attempt.getStudent().getId(),
                attempt.getStudent().getFullName(),
                attempt.getStartedAt(),
                attempt.getSubmittedAt(),
                totalAwarded(answers),
                totalPossible(paper),
                attempt.getScore(),
                attempt.getPassed(),
                timedOut,
                submitted && attempt.getScore() == null,
                results);
    }

    // The answer carries the average of its completed reviews, so a single
    // reviewer cannot decide the mark alone
    private void applyPeerMarks(QuizAnswer answer) {
        List<PeerReview> completed = peerReviewRepository
                .findByAnswerIdAndStatus(
                        answer.getId(),
                        PeerReviewStatus.COMPLETED);

        if (completed.isEmpty()) {
            return;
        }

        BigDecimal total = BigDecimal.ZERO;

        for (PeerReview review : completed) {
            if (review.getAwardedMarks() != null) {
                total = total.add(review.getAwardedMarks());
            }
        }

        BigDecimal average = total.divide(
                BigDecimal.valueOf(completed.size()),
                2,
                RoundingMode.HALF_UP);

        answer.setAwardedMarks(average);
        quizAnswerRepository.save(answer);
    }

    private BigDecimal requireMarksWithin(
            Question question,
            BigDecimal awarded) {
        if (awarded == null) {
            throw new IllegalArgumentException(
                    "An awarded mark is required for question "
                            + question.getId());
        }

        BigDecimal possible = marks(question);

        if (awarded.signum() < 0 || awarded.compareTo(possible) > 0) {
            throw new IllegalArgumentException(
                    "The awarded marks of question " + question.getId()
                            + " must be between 0 and "
                            + possible.toPlainString());
        }

        return awarded.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal totalAwarded(List<QuizAnswer> answers) {
        BigDecimal total = ZERO_MARKS;

        for (QuizAnswer answer : answers) {
            if (answer.getAwardedMarks() != null) {
                total = total.add(answer.getAwardedMarks());
            }
        }

        return total;
    }

    private BigDecimal totalPossible(List<Question> paper) {
        BigDecimal total = ZERO_MARKS;

        for (Question question : paper) {
            total = total.add(marks(question));
        }

        return total;
    }

    private BigDecimal percentage(
            BigDecimal awarded,
            BigDecimal possible) {
        if (possible.signum() == 0) {
            return ZERO_MARKS;
        }

        return awarded.multiply(HUNDRED)
                .divide(possible, 2, RoundingMode.HALF_UP);
    }

    private BigDecimal marks(Question question) {
        return question.getMarks() == null
                ? ZERO_MARKS
                : question.getMarks();
    }

    private int passingScore(QuizAttempt attempt) {
        Integer passingScore = attempt.getQuiz().getPassingScore();

        return passingScore == null ? 60 : passingScore;
    }

    // A null limit means the attempt is open until the student submits
    private LocalDateTime deadlineOf(QuizAttempt attempt) {
        if (attempt.getStartedAt() == null) {
            return null;
        }

        Integer minutes = attempt.getQuiz().getTimeLimitMinutes();

        if (minutes == null || minutes < 1) {
            return null;
        }

        return attempt.getStartedAt().plusMinutes(minutes);
    }

    private String joinQuestionIds(List<Question> paper) {
        return paper.stream()
                .map(question -> String.valueOf(question.getId()))
                .collect(Collectors.joining(","));
    }

    private List<Long> parseIds(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }

        List<Long> ids = new ArrayList<>();

        for (String part : csv.split(",")) {
            String trimmed = part.trim();

            if (trimmed.isEmpty()) {
                continue;
            }

            try {
                ids.add(Long.valueOf(trimmed));
            } catch (NumberFormatException exception) {
                // A corrupt paper cannot be graded; the quiz's own questions
                // are the only safe fallback
                return List.of();
            }
        }

        return ids;
    }

    // The acting account comes from the security context, so no caller has to
    // pass it and a student cannot attempt a quiz of somebody else
    private User currentUser() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new AccessDeniedException("No signed-in account");
        }

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException(
                        "User not found: " + email));
    }

    private boolean isStaff(User user) {
        return user.getRole() == UserRole.INSTRUCTOR
                || user.getRole() == UserRole.ADMIN;
    }

    private void requireOwnerOrAdministrator(
            QuizAttempt attempt,
            User actor) {
        if (actor.getRole() == UserRole.ADMIN) {
            return;
        }

        if (!attempt.getStudent().getId().equals(actor.getId())) {
            throw new AccessDeniedException(
                    "The attempt belongs to another student: "
                            + attempt.getId());
        }
    }

    private void requireOwnerOrStaff(QuizAttempt attempt, User actor) {
        if (isStaff(actor)) {
            return;
        }

        if (!attempt.getStudent().getId().equals(actor.getId())) {
            throw new AccessDeniedException(
                    "The attempt belongs to another student: "
                            + attempt.getId());
        }
    }

    private Quiz getQuiz(Long id) {
        return quizRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Quiz not found: " + id));
    }

    private QuizAttempt getAttempt(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("An attempt id is required");
        }

        return quizAttemptRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Quiz attempt not found: " + id));
    }

    private User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "User not found: " + id));
    }

    private PeerReviewResponse toResponse(PeerReview review) {
        QuizAnswer answer = review.getAnswer();
        Question question = answer.getQuestion();

        return new PeerReviewResponse(
                review.getId(),
                answer.getId(),
                answer.getAttempt().getId(),
                question.getId(),
                question.getQuestionText(),
                answer.getAnswerText(),
                review.getReviewer().getId(),
                review.getReviewer().getFullName(),
                review.getStatus(),
                question.getMarks(),
                review.getAwardedMarks(),
                review.getComment(),
                review.getAssignedAt(),
                review.getCompletedAt());
    }
}
