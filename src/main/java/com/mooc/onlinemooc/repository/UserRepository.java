package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.User;
import com.mooc.onlinemooc.entity.UserRole;
import com.mooc.onlinemooc.entity.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    List<User> findByRole(UserRole role);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByRoleAndDeletedFalse(UserRole role);

    long countByRoleAndDeletedFalse(UserRole role);

    // Used before disabling an account: only live, enabled administrators
    // count towards the "somebody can still get in" guarantee
    long countByRoleAndDeletedFalseAndStatus(
            UserRole role,
            UserStatus status);

    List<User> findByDeletedFalse();

    List<User> findByRoleAndDeletedFalse(UserRole Role);

    // The account directory an administrator pages through. A null filter is
    // not a filter, so the "is null" test lets one query serve every
    // combination of the three. The upper bound of the registration range is
    // exclusive because the request carries a date while the column holds a
    // timestamp, and the service turns the end date into the next midnight.
    @Query("""
            select u from User u
            where u.deleted = false
              and (:status is null or u.status = :status)
              and (:role is null or u.role = :role)
              and (:registeredFrom is null or u.createdAt >= :registeredFrom)
              and (:registeredUntil is null or u.createdAt < :registeredUntil)
            """)
    Page<User> search(
            @Param("status") UserStatus status,
            @Param("role") UserRole role,
            @Param("registeredFrom") LocalDateTime registeredFrom,
            @Param("registeredUntil") LocalDateTime registeredUntil,
            Pageable pageable);
}
