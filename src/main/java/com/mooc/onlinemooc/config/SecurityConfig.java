package com.mooc.onlinemooc.config;

import com.mooc.onlinemooc.filter.AuthTokenAuthenticationFilter;
import com.mooc.onlinemooc.service.AuthTokenService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

/**
 * Two ways in: a bearer token issued by /auth/login, or HTTP Basic for scripts
 * and the bootstrap administrator. Credentials are loaded by
 * UserDetailsServiceImpl and verified against the BCrypt hashes stored in the
 * users table. Every endpoint outside /auth needs a signed-in account, and
 * writing to the user or instructor directory needs the ADMIN role.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final HandlerExceptionResolver exceptionResolver;

    private final AuthTokenService authTokenService;

    public SecurityConfig(
            @Qualifier("handlerExceptionResolver")
            HandlerExceptionResolver exceptionResolver,
            AuthTokenService authTokenService) {

        this.exceptionResolver = exceptionResolver;
        this.authTokenService = authTokenService;
    }

    // A BCrypt hash is 60 characters, so it fits the 100 character column
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Built from the single UserDetailsService bean and the encoder above, so
    // /auth/login checks passwords exactly like HTTP Basic does
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {
        http
                // API clients do not carry a browser session or CSRF cookie
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        // The error dispatch stays open so our error body renders
                        .requestMatchers("/error").permitAll()

                        // The account flows a client reaches without a token
                        .requestMatchers(HttpMethod.POST,
                                "/auth/register",
                                "/auth/login",
                                "/auth/2fa/verify",
                                "/auth/forgot-password",
                                "/auth/reset-password",
                                "/auth/verify-email")
                        .permitAll()

                        // Another account's sign-in history and the overview
                        // are administrative views; the caller's own history
                        // stays below
                        .requestMatchers(HttpMethod.GET,
                                "/auth/login-activity/*")
                        .hasRole("ADMIN")

                        // The whole administrative surface is behind the
                        // ADMIN role, so the controller repeats no check
                        .requestMatchers("/admin/**")
                        .hasRole("ADMIN")

                        // A user rotates their own password, proving it
                        // with the current one inside the service
                        .requestMatchers(HttpMethod.PUT, "/users/*/password")
                        .authenticated()

                        // Changing, deleting or resetting a user is an
                        // administrative operation
                        .requestMatchers(HttpMethod.PUT, "/users/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/users/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/users/**")
                        .hasRole("ADMIN")

                        // same for the instructor directory
                        .requestMatchers(HttpMethod.POST, "/instructors/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/instructors/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/instructors/**")
                        .hasRole("ADMIN")

                        // resubmitting is the applicant reopening their own
                        // rejected application, every other update is a review
                        .requestMatchers(HttpMethod.PUT,
                                "/instructor-applications/*/resubmit")
                        .authenticated()
                        .requestMatchers(HttpMethod.PUT,
                                "/instructor-applications/**")
                        .hasRole("ADMIN")

                        // the review queue is only listed for an administrator,
                        // the status filter is part of that queue
                        .requestMatchers(HttpMethod.GET,
                                "/instructor-applications/pending")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET,
                                "/instructor-applications/status/*")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET,
                                "/instructor-applications")
                        .hasRole("ADMIN")

                        // reviewing a change to a sensitive profile attribute
                        // is an administrative operation, editing is not
                        .requestMatchers(HttpMethod.PUT,
                                "/instructor-profiles/change-requests/*/approve")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT,
                                "/instructor-profiles/change-requests/*/reject")
                        .hasRole("ADMIN")

                        // the change request queue is only listed for an
                        // administrator
                        .requestMatchers(HttpMethod.GET,
                                "/instructor-profiles/change-requests")
                        .hasRole("ADMIN")

                        // the administrative enrollment surface: manual
                        // grants, the filtered register, the history trail and
                        // the export; a student enrolling themselves stays
                        // below
                        .requestMatchers("/enrollments/admin/**")
                        .hasRole("ADMIN")

                        // publishing the window a quiz accepts attempts in,
                        // and maintaining the question banks it draws from,
                        // is teaching staff work
                        .requestMatchers(HttpMethod.POST, "/quiz-schedules/**")
                        .hasAnyRole("INSTRUCTOR", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/quiz-schedules/**")
                        .hasAnyRole("INSTRUCTOR", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/quiz-schedules/**")
                        .hasAnyRole("INSTRUCTOR", "ADMIN")

                        .requestMatchers(HttpMethod.POST, "/question-banks/**")
                        .hasAnyRole("INSTRUCTOR", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/question-banks/**")
                        .hasAnyRole("INSTRUCTOR", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/question-banks/**")
                        .hasAnyRole("INSTRUCTOR", "ADMIN")

                        // grading a written answer and handing it to a peer
                        // is a staff decision; opening and submitting an
                        // attempt stays with the student
                        .requestMatchers(HttpMethod.PUT,
                                "/quiz-attempts/*/grade")
                        .hasAnyRole("INSTRUCTOR", "ADMIN")
                        .requestMatchers(HttpMethod.POST,
                                "/quiz-attempts/*/peer-reviews")
                        .hasAnyRole("INSTRUCTOR", "ADMIN")

                        // the register of every hand-in, and the register of
                        // one assignment, is a teaching view; a student's own
                        // list stays below and is narrowed to their seat
                        .requestMatchers(HttpMethod.GET, "/submissions")
                        .hasAnyRole("INSTRUCTOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET,
                                "/submissions/assignment/*")
                        .hasAnyRole("INSTRUCTOR", "ADMIN")

                        // handing work in is the student's action alone
                        .requestMatchers(HttpMethod.POST, "/submissions")
                        .hasRole("STUDENT")

                        // marking a hand-in is a staff decision; handing
                        // work in stays with the student
                        .requestMatchers(HttpMethod.PUT,
                                "/submissions/*/grade")
                        .hasAnyRole("INSTRUCTOR", "ADMIN")

                        // removing a hand-in is a staff decision as well
                        .requestMatchers(HttpMethod.DELETE,
                                "/submissions/*")
                        .hasAnyRole("INSTRUCTOR", "ADMIN")

                        // every other endpoint only requires a valid account
                        .anyRequest().authenticated())
                .httpBasic(basic -> basic
                        .authenticationEntryPoint(this::writeUnauthorized))
                .addFilterBefore(
                        new AuthTokenAuthenticationFilter(authTokenService),
                        UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(handling -> handling
                        .accessDeniedHandler(this::writeForbidden));

        return http.build();
    }

    // Handle a caller that is not authenticated or sent bad credentials
    private void writeUnauthorized(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception) {
        exceptionResolver.resolveException(
                request,
                response,
                null,
                exception);
    }

    // Handle an authenticated caller whose role is not allowed to continue
    private void writeForbidden(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException exception) {
        exceptionResolver.resolveException(
                request,
                response,
                null,
                exception);
    }
}
