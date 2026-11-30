package com.mooc.onlinemooc;

import com.mooc.onlinemooc.entity.AuditLog;
import com.mooc.onlinemooc.entity.Category;
import com.mooc.onlinemooc.entity.Course;
import com.mooc.onlinemooc.entity.CoursePrerequisite;
import com.mooc.onlinemooc.entity.CourseStatus;
import com.mooc.onlinemooc.entity.Enrollment;
import com.mooc.onlinemooc.entity.Notification;
import com.mooc.onlinemooc.entity.Order;
import com.mooc.onlinemooc.entity.OrderItem;
import com.mooc.onlinemooc.entity.OrderStatus;
import com.mooc.onlinemooc.entity.Payment;
import com.mooc.onlinemooc.entity.PaymentStatus;
import com.mooc.onlinemooc.entity.User;
import com.mooc.onlinemooc.entity.UserRole;
import com.mooc.onlinemooc.repository.AuditLogRepository;
import com.mooc.onlinemooc.repository.CategoryRepository;
import com.mooc.onlinemooc.repository.CoursePrerequisiteRepository;
import com.mooc.onlinemooc.repository.CourseRepository;
import com.mooc.onlinemooc.repository.EnrollmentRepository;
import com.mooc.onlinemooc.repository.NotificationRepository;
import com.mooc.onlinemooc.repository.OrderItemRepository;
import com.mooc.onlinemooc.repository.OrderRepository;
import com.mooc.onlinemooc.repository.PaymentRepository;
import com.mooc.onlinemooc.repository.UserRepository;
import com.mooc.onlinemooc.service.EmailService;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.dao.DataIntegrityViolationException;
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
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Exercises the enrollment flow over real HTTP: the signed-in student is
 * resolved from the credentials, the course has to be published, required
 * prerequisites have to be held, a second seat for the same course is refused,
 * a paid course needs a settled order, and the seat ends with a notification,
 * an audit row and a confirmation mail. The administrative surface is covered
 * as well: the role gate, the manual grant that skips the payment gate, the
 * filtered register, the student history and the CSV export.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(EnrollmentIntegrationTests.RecordingEmailConfiguration.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class EnrollmentIntegrationTests {

    private static final String PASSWORD = "Enrollment123!";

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
    private CoursePrerequisiteRepository coursePrerequisiteRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RecordingEmailService emailRecorder;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    private User admin;
    private User freeStudent;
    private User unpreparedStudent;
    private User prerequisiteStudent;
    private User recommendedStudent;
    private User duplicateStudent;
    private User orderlessStudent;
    private User pendingOrderStudent;
    private User unpaidOrderStudent;
    private User paidStudent;
    private User foreignOrderStudent;
    private User manualStudent;
    private User exportStudent;

    private Course freeCourse;
    private Course paidCourse;
    private Course draftCourse;
    private Course prerequisiteCourse;
    private Course advancedCourse;
    private Course recommendedCourse;

    private String prerequisiteCourseTitle;

    private Long pendingOrderId;
    private Long unpaidOrderId;
    private Long paidOrderId;
    private Long foreignOrderId;

    @BeforeAll
    void seedDatabase() {

        String suffix = UUID.randomUUID().toString();

        User instructor = saveUser(
                "instructor", suffix, UserRole.INSTRUCTOR);
        admin = saveUser("admin", suffix, UserRole.ADMIN);

        freeStudent = saveUser("free", suffix, UserRole.STUDENT);
        unpreparedStudent = saveUser(
                "unprepared", suffix, UserRole.STUDENT);
        prerequisiteStudent = saveUser(
                "prerequisite", suffix, UserRole.STUDENT);
        recommendedStudent = saveUser(
                "recommended", suffix, UserRole.STUDENT);
        duplicateStudent = saveUser(
                "duplicate", suffix, UserRole.STUDENT);
        orderlessStudent = saveUser(
                "orderless", suffix, UserRole.STUDENT);
        pendingOrderStudent = saveUser(
                "pending-order", suffix, UserRole.STUDENT);
        unpaidOrderStudent = saveUser(
                "unpaid-order", suffix, UserRole.STUDENT);
        paidStudent = saveUser("paid", suffix, UserRole.STUDENT);
        foreignOrderStudent = saveUser(
                "foreign-order", suffix, UserRole.STUDENT);
        manualStudent = saveUser("manual", suffix, UserRole.STUDENT);
        exportStudent = saveUser("export", suffix, UserRole.STUDENT);

        Category category = new Category();
        category.setName("Enrollment " + suffix);
        category.setDescription("Category used by the enrollment tests");
        category = categoryRepository.save(category);

        freeCourse = saveCourse(
                instructor,
                category,
                "Free enrollment course " + suffix,
                "0.00",
                CourseStatus.PUBLISHED);

        paidCourse = saveCourse(
                instructor,
                category,
                "Paid enrollment course " + suffix,
                "99.00",
                CourseStatus.PUBLISHED);

        draftCourse = saveCourse(
                instructor,
                category,
                "Draft enrollment course " + suffix,
                "0.00",
                CourseStatus.DRAFT);

        prerequisiteCourseTitle = "Prerequisite course " + suffix;
        prerequisiteCourse = saveCourse(
                instructor,
                category,
                prerequisiteCourseTitle,
                "0.00",
                CourseStatus.PUBLISHED);

        advancedCourse = saveCourse(
                instructor,
                category,
                "Advanced enrollment course " + suffix,
                "0.00",
                CourseStatus.PUBLISHED);

        recommendedCourse = saveCourse(
                instructor,
                category,
                "Recommended enrollment course " + suffix,
                "0.00",
                CourseStatus.PUBLISHED);

        savePrerequisite(advancedCourse, prerequisiteCourse, true);
        savePrerequisite(recommendedCourse, prerequisiteCourse, false);

        // This student already holds the required prerequisite
        saveEnrollment(prerequisiteStudent, prerequisiteCourse);

        // This student already holds a seat in the free course
        saveEnrollment(duplicateStudent, freeCourse);

        Order pendingOrder = saveOrder(
                pendingOrderStudent, OrderStatus.PENDING, "99.00");
        saveOrderItem(pendingOrder, paidCourse, "99.00");
        pendingOrderId = pendingOrder.getId();

        Order unpaidOrder = saveOrder(
                unpaidOrderStudent, OrderStatus.PAID, "99.00");
        saveOrderItem(unpaidOrder, paidCourse, "99.00");
        unpaidOrderId = unpaidOrder.getId();

        Order paidOrder = saveOrder(
                paidStudent, OrderStatus.PAID, "99.00");
        saveOrderItem(paidOrder, paidCourse, "99.00");
        savePayment(paidOrder, PaymentStatus.COMPLETED, "99.00");
        paidOrderId = paidOrder.getId();

        // A settled order of a different student, sent by somebody else
        Order foreignOrder = saveOrder(
                paidStudent, OrderStatus.PAID, "99.00");
        saveOrderItem(foreignOrder, paidCourse, "99.00");
        savePayment(foreignOrder, PaymentStatus.COMPLETED, "99.00");
        foreignOrderId = foreignOrder.getId();
    }

    @BeforeEach
    void resetRecorder() {
        emailRecorder.reset();
    }

    // Step one: no credentials, no enrollment
    @Test
    void requireAuthenticationBeforeEnrolling() throws Exception {

        HttpResponse<String> response = send(
                "POST",
                "/enrollments",
                "{\"courseId\": " + freeCourse.getId() + "}",
                null);

        assertEquals(401, response.statusCode());
    }

    // Steps six and seven: the seat is created and the student is told
    @Test
    void enrollFreeCourseCreatesActiveSeatAndConfirms() throws Exception {

        HttpResponse<String> response = post(
                "/enrollments",
                "{\"courseId\": " + freeCourse.getId() + "}",
                basic(freeStudent));

        assertEquals(201, response.statusCode());

        String body = response.body();

        assertTrue(body.contains("\"status\":\"ACTIVE\""));
        assertTrue(body.contains("\"studentId\":" + freeStudent.getId()));
        assertTrue(body.contains(
                "\"courseId\":" + freeCourse.getId()));
        assertTrue(body.contains("\"enrolledAt\":\""));
        assertFalse(body.contains("\"enrolledAt\":null"));

        Long enrollmentId = extractId(body);

        assertTrue(enrollmentRepository.existsById(enrollmentId));

        List<Notification> notifications = notificationRepository
                .findByUserIdOrderByCreatedAtDesc(freeStudent.getId());

        assertTrue(notifications.stream().anyMatch(notification ->
                "ENROLLMENT".equals(
                        notification.getNotificationType())));

        assertTrue(emailRecorder.wasSentTo(
                freeStudent.getEmail(), freeCourse.getTitle()));

        List<AuditLog> auditLogs = auditLogRepository
                .findByEntityTypeAndEntityIdOrderByCreatedAtDesc(
                        "Enrollment", enrollmentId);

        assertTrue(auditLogs.stream().anyMatch(log ->
                "STUDENT_ENROLLED".equals(log.getAction())));
    }

    // Step two: a draft course takes no students
    @Test
    void rejectEnrollmentInUnpublishedCourse() throws Exception {

        HttpResponse<String> response = post(
                "/enrollments",
                "{\"courseId\": " + draftCourse.getId() + "}",
                basic(freeStudent));

        assertEquals(409, response.statusCode());
        assertTrue(response.body().contains("not published"));
        assertFalse(enrollmentRepository.existsByUserIdAndCourseId(
                freeStudent.getId(), draftCourse.getId()));
    }

    // Step three: the required prerequisite is missing
    @Test
    void rejectEnrollmentWhenRequiredPrerequisiteIsMissing()
            throws Exception {

        HttpResponse<String> response = post(
                "/enrollments",
                "{\"courseId\": " + advancedCourse.getId() + "}",
                basic(unpreparedStudent));

        assertEquals(409, response.statusCode());
        assertTrue(response.body().contains(prerequisiteCourseTitle));
    }

    // Step three: a held prerequisite opens the advanced course
    @Test
    void allowEnrollmentWhenRequiredPrerequisiteIsHeld() throws Exception {

        HttpResponse<String> response = post(
                "/enrollments",
                "{\"courseId\": " + advancedCourse.getId() + "}",
                basic(prerequisiteStudent));

        assertEquals(201, response.statusCode());
        assertTrue(response.body().contains("\"status\":\"ACTIVE\""));
    }

    // Step three: a recommended prerequisite never blocks
    @Test
    void recommendedPrerequisiteDoesNotBlockEnrollment() throws Exception {

        HttpResponse<String> response = post(
                "/enrollments",
                "{\"courseId\": " + recommendedCourse.getId() + "}",
                basic(recommendedStudent));

        assertEquals(201, response.statusCode());
    }

    // Step four: the service refuses a second seat
    @Test
    void rejectDuplicateEnrollment() throws Exception {

        HttpResponse<String> response = post(
                "/enrollments",
                "{\"courseId\": " + freeCourse.getId() + "}",
                basic(duplicateStudent));

        assertEquals(409, response.statusCode());
        assertTrue(response.body().contains("already enrolled"));

        assertEquals(1, enrollmentRepository
                .findByUserId(duplicateStudent.getId())
                .size());
    }

    // Step four: the unique constraint is the backstop for a write that
    // bypasses the service guard
    @Test
    void uniqueConstraintRefusesASecondSeat() {

        Enrollment duplicate = new Enrollment();
        duplicate.setUser(duplicateStudent);
        duplicate.setCourse(freeCourse);

        assertThrows(DataIntegrityViolationException.class,
                () -> enrollmentRepository.save(duplicate));
    }

    // Step five: a paid course cannot be taken without an order
    @Test
    void rejectPaidCourseWithoutOrder() throws Exception {

        HttpResponse<String> response = post(
                "/enrollments",
                "{\"courseId\": " + paidCourse.getId() + "}",
                basic(orderlessStudent));

        assertEquals(400, response.statusCode());
        assertTrue(response.body().contains("order id is required"));
    }

    // Step five: an order that was never paid
    @Test
    void rejectPendingOrder() throws Exception {

        HttpResponse<String> response = post(
                "/enrollments",
                paidPayload(pendingOrderId),
                basic(pendingOrderStudent));

        assertEquals(409, response.statusCode());
        assertTrue(response.body().contains("not paid"));
    }

    // Step five: somebody else's order cannot be redeemed
    @Test
    void rejectOrderOfAnotherStudent() throws Exception {

        HttpResponse<String> response = post(
                "/enrollments",
                paidPayload(foreignOrderId),
                basic(foreignOrderStudent));

        assertEquals(409, response.statusCode());
        assertTrue(response.body().contains("another student"));
    }

    // Step five: a paid order without a completed payment row
    @Test
    void rejectPaidOrderWithoutCompletedPayment() throws Exception {

        HttpResponse<String> response = post(
                "/enrollments",
                paidPayload(unpaidOrderId),
                basic(unpaidOrderStudent));

        assertEquals(409, response.statusCode());
        assertTrue(response.body().contains("completed payment"));
    }

    // Steps five to seven: a settled order buys the seat
    @Test
    void enrollPaidCourseWithSettledOrder() throws Exception {

        HttpResponse<String> response = post(
                "/enrollments",
                paidPayload(paidOrderId),
                basic(paidStudent));

        assertEquals(201, response.statusCode());
        assertTrue(response.body().contains("\"status\":\"ACTIVE\""));
        assertTrue(response.body().contains(
                "\"courseId\":" + paidCourse.getId()));

        assertTrue(emailRecorder.wasSentTo(
                paidStudent.getEmail(), paidCourse.getTitle()));

        assertTrue(notificationRepository
                .findByUserIdOrderByCreatedAtDesc(paidStudent.getId())
                .stream()
                .anyMatch(notification -> "ENROLLMENT".equals(
                        notification.getNotificationType())));
    }

    // The manual grant is behind the ADMIN role
    @Test
    void rejectManualEnrollmentWithoutTheAdminRole() throws Exception {

        HttpResponse<String> response = send(
                "POST",
                "/enrollments/admin",
                manualPayload(manualStudent, freeCourse, "Student grant"),
                basic(freeStudent));

        assertEquals(403, response.statusCode());
        assertFalse(enrollmentRepository.existsByUserIdAndCourseId(
                manualStudent.getId(), freeCourse.getId()));
    }

    // The administrative register is behind the ADMIN role
    @Test
    void rejectAdminRegisterWithoutTheAdminRole() throws Exception {

        HttpResponse<String> response = get(
                "/enrollments/admin",
                basic(freeStudent));

        assertEquals(403, response.statusCode());
    }

    // An administrator grants a seat without the prerequisite and payment
    // gates, and the audit row carries the reason
    @Test
    void adminGrantsSeatManually() throws Exception {

        HttpResponse<String> response = send(
                "POST",
                "/enrollments/admin",
                manualPayload(
                        manualStudent,
                        advancedCourse,
                        "Scholarship grant"),
                basic(admin));

        assertEquals(201, response.statusCode());
        assertTrue(response.body().contains(
                "\"studentId\":" + manualStudent.getId()));

        Long enrollmentId = extractId(response.body());

        List<AuditLog> auditLogs = auditLogRepository
                .findByEntityTypeAndEntityIdOrderByCreatedAtDesc(
                        "Enrollment", enrollmentId);

        assertTrue(auditLogs.stream().anyMatch(log ->
                "MANUAL_ENROLLMENT_CREATED".equals(log.getAction())
                        && log.getDetails().contains(
                                "Scholarship grant")));

        assertTrue(emailRecorder.wasSentTo(
                manualStudent.getEmail(), advancedCourse.getTitle()));
    }

    // The register can be narrowed down to one student
    @Test
    void adminSeesTheFilteredEnrollmentRegister() throws Exception {

        HttpResponse<String> response = get(
                "/enrollments/admin?studentId=" + duplicateStudent.getId(),
                basic(admin));

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"totalElements\":1"));
        assertTrue(response.body().contains(freeCourse.getTitle()));
        assertTrue(response.body().contains(
                "\"studentId\":" + duplicateStudent.getId()));
    }

    // The history of one student, newest seat first
    @Test
    void adminSeesTheStudentHistory() throws Exception {

        HttpResponse<String> response = get(
                "/enrollments/admin/students/" + duplicateStudent.getId()
                        + "/history",
                basic(admin));

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains(freeCourse.getTitle()));
        assertTrue(response.body().contains("\"status\":\"ACTIVE\""));
    }

    // The whole register as a CSV a spreadsheet can open
    @Test
    void exportListsEnrollmentsAsCsv() throws Exception {

        HttpResponse<String> enrolled = post(
                "/enrollments",
                "{\"courseId\": " + freeCourse.getId() + "}",
                basic(exportStudent));

        assertEquals(201, enrolled.statusCode());

        HttpResponse<String> response = get(
                "/enrollments/admin/export",
                basic(admin));

        assertEquals(200, response.statusCode());
        assertTrue(response.headers()
                .firstValue("Content-Type")
                .orElse("")
                .startsWith("text/csv"));
        assertTrue(response.body().startsWith(
                "enrollment_id,student_id"));
        assertTrue(response.body().contains(exportStudent.getEmail()));
        assertTrue(response.body().contains(freeCourse.getTitle()));
    }

    private User saveUser(
            String label,
            String suffix,
            UserRole role) {

        User user = new User();
        user.setFullName("Test " + label);
        user.setEmail("enrollment-" + label + "-" + suffix
                + "@test.local");
        user.setPasswordHash(passwordEncoder.encode(PASSWORD));
        user.setRole(role);

        return userRepository.save(user);
    }

    private Course saveCourse(
            User instructor,
            Category category,
            String title,
            String price,
            CourseStatus status) {

        Course course = new Course();
        course.setInstructor(instructor);
        course.setCategory(category);
        course.setTitle(title);
        course.setDescription("Course used by the enrollment tests");
        course.setPrice(new BigDecimal(price));
        course.setStatus(status);

        return courseRepository.save(course);
    }

    private void savePrerequisite(
            Course course,
            Course prerequisiteCourse,
            boolean required) {

        CoursePrerequisite prerequisite = new CoursePrerequisite();
        prerequisite.setCourse(course);
        prerequisite.setPrerequisiteCourse(prerequisiteCourse);
        prerequisite.setRequired(required);

        coursePrerequisiteRepository.save(prerequisite);
    }

    private Enrollment saveEnrollment(User student, Course course) {

        Enrollment enrollment = new Enrollment();
        enrollment.setUser(student);
        enrollment.setCourse(course);

        return enrollmentRepository.save(enrollment);
    }

    private Order saveOrder(
            User student,
            OrderStatus status,
            String amount) {

        Order order = new Order();
        order.setStudent(student);
        order.setTotalAmount(new BigDecimal(amount));
        order.setStatus(status);

        return orderRepository.save(order);
    }

    private void saveOrderItem(
            Order order,
            Course course,
            String price) {

        OrderItem item = new OrderItem();
        item.setOrder(order);
        item.setCourse(course);
        item.setPrice(new BigDecimal(price));

        orderItemRepository.save(item);
    }

    private void savePayment(
            Order order,
            PaymentStatus status,
            String amount) {

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setProvider("TEST");
        payment.setAmount(new BigDecimal(amount));
        payment.setStatus(status);

        if (status == PaymentStatus.COMPLETED) {
            payment.setPaidAt(LocalDateTime.now());
        }

        paymentRepository.save(payment);
    }

    private String paidPayload(Long orderId) {
        return """
                {
                  "courseId": %d,
                  "orderId": %d
                }
                """.formatted(paidCourse.getId(), orderId);
    }

    private String manualPayload(
            User student,
            Course course,
            String note) {
        return """
                {
                  "studentId": %d,
                  "courseId": %d,
                  "note": "%s"
                }
                """.formatted(student.getId(), course.getId(), note);
    }

    private Long extractId(String body) {

        Matcher matcher = ID_PATTERN.matcher(body);

        assertTrue(matcher.find(), "No id in response: " + body);

        return Long.valueOf(matcher.group(1));
    }

    private String basic(User user) {

        return "Basic " + Base64.getEncoder().encodeToString(
                (user.getEmail() + ":" + PASSWORD)
                        .getBytes(StandardCharsets.UTF_8));
    }

    private HttpResponse<String> get(String path, String authorization)
            throws Exception {
        return send("GET", path, null, authorization);
    }

    private HttpResponse<String> post(
            String path,
            String body,
            String authorization) throws Exception {
        return send("POST", path, body, authorization);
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

    /**
     * The production mail transport only writes the message to the log, so the
     * test substitutes a recorder and asserts the confirmation itself.
     */
    @TestConfiguration
    static class RecordingEmailConfiguration {

        @Bean
        @Primary
        RecordingEmailService recordingEmailService() {
            return new RecordingEmailService();
        }
    }

    static class RecordingEmailService implements EmailService {

        private final List<String> confirmations =
                Collections.synchronizedList(new ArrayList<>());

        @Override
        public void sendEmailVerification(
                String to,
                String fullName,
                String token) {
        }

        @Override
        public void sendPasswordReset(
                String to,
                String fullName,
                String token) {
        }

        @Override
        public void sendTwoFactorCode(
                String to,
                String fullName,
                String code) {
        }

        @Override
        public void sendEnrollmentConfirmation(
                String to,
                String fullName,
                String courseTitle) {

            confirmations.add(to + "|" + courseTitle);
        }

        boolean wasSentTo(String to, String courseTitle) {
            return confirmations.contains(to + "|" + courseTitle);
        }

        void reset() {
            confirmations.clear();
        }
    }
}
