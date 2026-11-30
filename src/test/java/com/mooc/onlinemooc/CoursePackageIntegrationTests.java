package com.mooc.onlinemooc;

import com.mooc.onlinemooc.entity.Category;
import com.mooc.onlinemooc.entity.Course;
import com.mooc.onlinemooc.entity.CourseStatus;
import com.mooc.onlinemooc.entity.User;
import com.mooc.onlinemooc.entity.UserRole;
import com.mooc.onlinemooc.repository.CategoryRepository;
import com.mooc.onlinemooc.repository.CourseRepository;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Exercises the /course-packages endpoints over real HTTP against a running
 * instance, covering the DTO payloads, the validation rules and the
 * publish/delete lifecycle.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CoursePackageIntegrationTests {

    private static final String PASSWORD = "Package123!";

    private static final Pattern ID_PATTERN =
            Pattern.compile("\"id\":(\\d+)");

    @Value("${local.server.port}")
    private int port;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    private Long instructorId;
    private Long studentId;
    private Long courseId;
    private String authorization;

    @BeforeAll
    void seedDatabase() {

        String suffix = UUID.randomUUID().toString();

        String instructorEmail =
                "package-instructor-" + suffix + "@test.local";
        String studentEmail =
                "package-student-" + suffix + "@test.local";

        User instructor = saveUser(instructorEmail, UserRole.INSTRUCTOR);
        User student = saveUser(studentEmail, UserRole.STUDENT);

        instructorId = instructor.getId();
        studentId = student.getId();

        authorization = "Basic " + Base64.getEncoder().encodeToString(
                (instructorEmail + ":" + PASSWORD)
                        .getBytes(StandardCharsets.UTF_8));

        Category category = new Category();
        category.setName("Packaging " + suffix);
        category.setDescription("Category used by the package tests");
        category = categoryRepository.save(category);

        Course course = new Course();
        course.setInstructor(instructor);
        course.setCategory(category);
        course.setTitle("Bundled course " + suffix);
        course.setDescription("Course used by the package tests");
        course.setPrice(new BigDecimal("49.00"));
        course.setStatus(CourseStatus.PUBLISHED);

        courseId = courseRepository.save(course).getId();
    }

    @Test
    void createPackageStartsAsDraft() throws Exception {

        HttpResponse<String> response = post("/course-packages", """
                {
                  "instructorId": %d,
                  "title": "Starter bundle",
                  "description": "Two courses in one purchase",
                  "price": 89.50
                }
                """.formatted(instructorId));

        assertEquals(201, response.statusCode());
        assertTrue(response.body().contains("\"status\":\"DRAFT\""));
        assertTrue(response.body().contains("\"itemCount\":0"));
        assertTrue(response.body().contains(
                "\"instructorId\":" + instructorId));

        Long packageId = extractId(response.body());

        HttpResponse<String> fetched =
                get("/course-packages/" + packageId);

        assertEquals(200, fetched.statusCode());
        assertTrue(fetched.body().contains("Starter bundle"));
    }

    @Test
    void addCourseToPackageRejectsDuplicate() throws Exception {

        Long packageId = createPackage("Duplicate guard");

        HttpResponse<String> added = post(
                "/course-packages/" + packageId + "/items",
                "{\"courseId\": " + courseId + "}");

        assertEquals(201, added.statusCode());
        assertTrue(added.body().contains("\"courseId\":" + courseId));

        HttpResponse<String> duplicate = post(
                "/course-packages/" + packageId + "/items",
                "{\"courseId\": " + courseId + "}");

        assertEquals(409, duplicate.statusCode());

        HttpResponse<String> items =
                get("/course-packages/" + packageId + "/items");

        assertEquals(200, items.statusCode());
        assertTrue(items.body().contains("\"packageId\":" + packageId));
        assertTrue(items.body().contains("\"sortOrder\":0"));
    }

    @Test
    void updatePackageKeepsOmittedFields() throws Exception {

        Long packageId = createPackage("Partial update");

        HttpResponse<String> updated = put(
                "/course-packages/" + packageId,
                "{\"title\": \"Renamed bundle\"}");

        assertEquals(200, updated.statusCode());
        assertTrue(updated.body().contains(
                "\"title\":\"Renamed bundle\""));
        assertTrue(updated.body().contains("Bundle description"));
        assertTrue(updated.body().contains("\"price\":25.0"));
    }

    @Test
    void publishPackageStampsPublishedAt() throws Exception {

        Long packageId = createPackage("Publishable");

        HttpResponse<String> published =
                put("/course-packages/" + packageId + "/publish");

        assertEquals(200, published.statusCode());
        assertTrue(published.body().contains(
                "\"status\":\"PUBLISHED\""));
        assertTrue(published.body().contains("\"publishedAt\":\""));
        assertFalse(published.body().contains("\"publishedAt\":null"));
    }

    @Test
    void deletePackageHidesItFromReads() throws Exception {

        Long packageId = createPackage("Deletable");

        HttpResponse<String> deleted =
                delete("/course-packages/" + packageId);

        assertEquals(204, deleted.statusCode());

        HttpResponse<String> fetched =
                get("/course-packages/" + packageId);

        assertEquals(404, fetched.statusCode());
    }

    @Test
    void rejectInvalidPackageRequests() throws Exception {

        HttpResponse<String> blankTitle = post("/course-packages", """
                {
                  "instructorId": %d,
                  "title": " ",
                  "description": "Missing title"
                }
                """.formatted(instructorId));

        assertEquals(400, blankTitle.statusCode());

        HttpResponse<String> studentOwner = post("/course-packages", """
                {
                  "instructorId": %d,
                  "title": "Student bundle",
                  "description": "Not offered by an instructor"
                }
                """.formatted(studentId));

        assertEquals(400, studentOwner.statusCode());
    }

    @Test
    void requireAuthentication() throws Exception {

        HttpResponse<String> response =
                send("GET", "/course-packages", null, null);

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

    private Long createPackage(String title) throws Exception {

        HttpResponse<String> response = post("/course-packages", """
                {
                  "instructorId": %d,
                  "title": "%s",
                  "description": "Bundle description",
                  "price": 25.00
                }
                """.formatted(instructorId, title));

        assertEquals(201, response.statusCode());

        return extractId(response.body());
    }

    private Long extractId(String body) {

        Matcher matcher = ID_PATTERN.matcher(body);

        assertTrue(matcher.find(), "No id in response: " + body);

        return Long.valueOf(matcher.group(1));
    }

    private HttpResponse<String> get(String path) throws Exception {
        return send("GET", path, null, authorization);
    }

    private HttpResponse<String> post(String path, String body)
            throws Exception {
        return send("POST", path, body, authorization);
    }

    private HttpResponse<String> put(String path) throws Exception {
        return send("PUT", path, null, authorization);
    }

    private HttpResponse<String> delete(String path) throws Exception {
        return send("DELETE", path, null, authorization);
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
