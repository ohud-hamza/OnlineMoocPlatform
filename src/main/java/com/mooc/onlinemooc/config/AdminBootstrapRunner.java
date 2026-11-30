package com.mooc.onlinemooc.config;

import com.mooc.onlinemooc.entity.User;
import com.mooc.onlinemooc.entity.UserRole;
import com.mooc.onlinemooc.entity.UserStatus;
import com.mooc.onlinemooc.repository.UserRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.regex.Pattern;

/**
 * Creates the first administrator account so a fresh deployment can reach the
 * admin-only endpoints. It runs on every startup but only acts while no live
 * administrator exists, so leaving it enabled is safe - and doing nothing on
 * the second startup is what makes it idempotent.
 */
@Component
public class AdminBootstrapRunner implements CommandLineRunner {

    private static final Logger log =
            LoggerFactory.getLogger(AdminBootstrapRunner.class);

    private static final String ADMIN_FULL_NAME = "Platform Administrator";

    // A value already shaped like a BCrypt hash is stored as-is
    private static final Pattern BCRYPT_HASH =
            Pattern.compile("\\A\\$2[aby]?\\$\\d\\d\\$[./A-Za-z0-9]{53}\\z");

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final boolean enabled;

    private final String adminEmail;

    private final String adminPassword;

    public AdminBootstrapRunner(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.bootstrap.admin.enabled:true}") boolean enabled,
            @Value("${app.bootstrap.admin.email:}") String adminEmail,
            @Value("${app.bootstrap.admin.password:}") String adminPassword) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.enabled = enabled;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {

        if (!enabled) {
            log.debug("Administrator bootstrap is disabled");
            return;
        }

        // The account is seeded once and never touched again
        if (userRepository.existsByRoleAndDeletedFalse(UserRole.ADMIN)) {
            log.debug("An administrator already exists, bootstrap skipped");
            return;
        }

        if (adminEmail == null || adminEmail.isBlank()) {
            log.warn("No administrator exists but "
                    + "app.bootstrap.admin.email is empty, "
                    + "so the initial account cannot be created");
            return;
        }

        if (adminPassword == null || adminPassword.isBlank()) {
            log.warn("No administrator exists but "
                    + "app.bootstrap.admin.password is empty, "
                    + "so the initial account cannot be created");
            return;
        }

        // Reusing a taken address would fail the unique constraint instead
        if (userRepository.existsByEmail(adminEmail)) {
            log.warn("No administrator exists but {} is already used by "
                    + "another account, so the initial administrator was "
                    + "not created; point app.bootstrap.admin.email at a "
                    + "free address", adminEmail);
            return;
        }

        if (userRepository.count() == 0) {
            log.warn("The users table is empty: this is the first start, "
                    + "creating the bootstrap administrator now");
        }

        User admin = new User();

        admin.setFullName(ADMIN_FULL_NAME);
        admin.setEmail(adminEmail);
        admin.setPasswordHash(encode(adminPassword));
        admin.setRole(UserRole.ADMIN);
        admin.setStatus(UserStatus.ACTIVE);
        admin.setDeleted(false);
        // The configured address is trusted, there is nobody to mail a link to
        admin.setEmailVerified(true);

        userRepository.save(admin);

        log.warn("Created bootstrap administrator {} with the configured "
                + "password; change it after the first deployment", adminEmail);
    }

    // A clear text setting is hashed here, an already hashed one is kept
    private String encode(String configuredPassword) {

        if (BCRYPT_HASH.matcher(configuredPassword).matches()) {
            return configuredPassword;
        }

        return passwordEncoder.encode(configuredPassword);
    }
}
