package com.mooc.onlinemooc;

import com.mooc.onlinemooc.entity.Category;
import com.mooc.onlinemooc.entity.Course;
import com.mooc.onlinemooc.entity.CoursePrerequisite;
import com.mooc.onlinemooc.entity.CourseSection;
import com.mooc.onlinemooc.entity.CourseStatus;
import com.mooc.onlinemooc.entity.CourseWishlist;
import com.mooc.onlinemooc.entity.Enrollment;
import com.mooc.onlinemooc.entity.Lesson;
import com.mooc.onlinemooc.entity.Review;
import com.mooc.onlinemooc.entity.User;
import com.mooc.onlinemooc.entity.UserRole;
import com.mooc.onlinemooc.repository.CategoryRepository;
import com.mooc.onlinemooc.repository.CoursePrerequisiteRepository;
import com.mooc.onlinemooc.repository.CourseRepository;
import com.mooc.onlinemooc.repository.CourseSectionRepository;
import com.mooc.onlinemooc.repository.CourseWishlistRepository;
import com.mooc.onlinemooc.repository.EnrollmentRepository;
import com.mooc.onlinemooc.repository.LessonRepository;
import com.mooc.onlinemooc.repository.ReviewRepository;
import com.mooc.onlinemooc.repository.UserRepository;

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
import java.util.Base64;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Exercises /course-comparison over real HTTP. Two courses are seeded with
 * different lessons, enrollments, reviews, prerequisites and wishlist rows so
 * every aggregated column of the response is checked.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CourseComparisonIntegrationTests {

    private static final String PASSWORD = "Comparison123!";

    @Value("${local.server.port}")
    private int port;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private CourseSectionRepository courseSectionRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private CourseWishlistRepository courseWishlistRepository;

    @Autowired
    private CoursePrerequisiteRepository coursePrerequisiteRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    private String authorization;
    private Long firstCourseId;
    private Long secondCourseId;
    private String firstTitle;
    private String secondTitle;

    @BeforeAll
    void seedDatabase() {

        String suffix = UUID.randomUUID().toString();

        String instructorEmail =
                "comparison-instructor-" + suffix + "@test.local";
        String firstStudentEmail =
                "comparison-student-one-" + suffix + "@test.local";
        String secondStudentEmail =
                "comparison-student-two-" + suffix + "@test.local";

        User instructor =
                saveUser(instructorEmail, UserRole.INSTRUCTOR);
        User firstStudent =
                saveUser(firstStudentEmail, UserRole.STUDENT);
        User secondStudent =
                saveUser(secondStudentEmail, UserRole.STUDENT);

        authorization = "Basic " + Base64.getEncoder().encodeToString(
                (instructorEmail + ":" + PASSWORD)
                        .getBytes(StandardCharsets.UTF_8));

        Category category = new Category();
        category.setName("Comparison " + suffix);
        category.setDescription("Category used by the comparison tests");
        category = categoryRepository.save(category);

        firstTitle = "Comparison A " + suffix;
        secondTitle = "Comparison B " + suffix;

        Course firstCourse = saveCourse(
                instructor,
                category,
                firstTitle,
                "100.00");
        Course secondCourse = saveCourse(
                instructor,
                category,
                secondTitle,
                "60.00");

        firstCourseId = firstCourse.getId();
        secondCourseId = secondCourse.getId();

        seedLesson(firstCourse, "First lesson", 300, 0);
        seedLesson(firstCourse, "Second lesson", 600, 1);
        seedLesson(secondCourse, "Only lesson", 120, 0);

        saveEnrollment(firstStudent, firstCourse);
        saveReview(firstStudent, firstCourse, 5);
        saveReview(secondStudent, firstCourse, 4);
        saveWishlist(firstStudent, firstCourse);
        savePrerequisite(secondCourse, firstCourse);
    }

    @Test
    void compareCoursesReturnsSideBySideMetrics() throws Exception {

        HttpResponse<String> response = get(
                "/course-comparison?ids="
                        + firstCourseId + "," + secondCourseId);

        assertEquals(200, response.statusCode());

        String body = response.body();

        assertTrue(body.contains("\"courseId\":" + firstCourseId));
        assertTrue(body.contains("\"courseId\":" + secondCourseId));
        assertTrue(body.contains(firstTitle));
        assertTrue(body.contains(secondTitle));
        assertTrue(body.contains("\"status\":\"PUBLISHED\""));
        assertTrue(body.contains("\"lessonCount\":2"));
        assertTrue(body.contains("\"totalDurationSeconds\":900"));
        assertTrue(body.contains("\"lessonCount\":1"));
        assertTrue(body.contains("\"totalDurationSeconds\":120"));
        assertTrue(body.contains("\"enrollmentCount\":1"));
        assertTrue(body.contains("\"reviewCount\":2"));
        assertTrue(body.contains("\"averageRating\":4.5"));
        assertTrue(body.contains("\"averageRating\":null"));
        assertTrue(body.contains("\"prerequisiteCount\":1"));
        assertTrue(body.contains("\"wishlistCount\":1"));
    }

    @Test
    void rejectComparisonWithOneCourse() throws Exception {

        HttpResponse<String> response =
                get("/course-comparison?ids=" + firstCourseId);

        assertEquals(400, response.statusCode());
    }

    @Test
    void rejectComparisonWithMoreThanFiveCourses() throws Exception {

        HttpResponse<String> response =
                get("/course-comparison?ids=1,2,3,4,5,6");

        assertEquals(400, response.statusCode());
    }

    @Test
    void reportMissingCourse() throws Exception {

        HttpResponse<String> response = get(
                "/course-comparison?ids="
                        + firstCourseId + ",999999999");

        assertEquals(404, response.statusCode());
    }

    @Test
    void requireAuthentication() throws Exception {

        HttpResponse<String> response = send(
                "GET",
                "/course-comparison?ids="
                        + firstCourseId + "," + secondCourseId,
                null,
                null);

        assertEquals(401, response.statusCode());
    }

    private User saveUser(String email, UserRole role) {

        User user = new User();
        user.setFullName("Test " + role.name().toLowerCase());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(PASSWORD));
        user.setRole(role);

        return userRepository.save(user);
    }

    private Course saveCourse(
            User instructor,
            Category category,
            String title,
            String price) {

        Course course = new Course();
        course.setInstructor(instructor);
        course.setCategory(category);
        course.setTitle(title);
        course.setDescription("Course used by the comparison tests");
        course.setPrice(new BigDecimal(price));
        course.setStatus(CourseStatus.PUBLISHED);

        return courseRepository.save(course);
    }

    private void seedLesson(
            Course course,
            String title,
            int durationSeconds,
            int sortOrder) {

        CourseSection section = new CourseSection();
        section.setCourse(course);
        section.setTitle(title + " section");
        section.setDescription("Section used by the comparison tests");
        section.setSortOrder(sortOrder);
        section = courseSectionRepository.save(section);

        Lesson lesson = new Lesson();
        lesson.setSection(section);
        lesson.setTitle(title);
        lesson.setContentType("VIDEO");
        lesson.setContentUrl(
                "https://example.test/lesson-" + sortOrder + ".mp4");
        lesson.setDurationSeconds(durationSeconds);
        lesson.setSortOrder(sortOrder);

        lessonRepository.save(lesson);
    }

    private void saveEnrollment(User student, Course course) {

        Enrollment enrollment = new Enrollment();
        enrollment.setUser(student);
        enrollment.setCourse(course);

        enrollmentRepository.save(enrollment);
    }

    private void saveReview(User student, Course course, int rating) {

        Review review = new Review();
        review.setStudent(student);
        review.setCourse(course);
        review.setRating(rating);
        review.setComment("Review used by the comparison tests");

        reviewRepository.save(review);
    }

    private void saveWishlist(User student, Course course) {

        CourseWishlist wishlist = new CourseWishlist();
        wishlist.setUser(student);
        wishlist.setCourse(course);

        courseWishlistRepository.save(wishlist);
    }

    private void savePrerequisite(Course course, Course prerequisite) {

        CoursePrerequisite link = new CoursePrerequisite();
        link.setCourse(course);
        link.setPrerequisiteCourse(prerequisite);
        link.setRequired(true);

        coursePrerequisiteRepository.save(link);
    }

    private HttpResponse<String> get(String path) throws Exception {
        return send("GET", path, null, authorization);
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
