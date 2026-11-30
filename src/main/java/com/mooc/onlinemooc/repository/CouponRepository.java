package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for managing Coupon records.
 * Spring Data JPA provides the implementation at runtime.
 */
public interface CouponRepository extends JpaRepository<Coupon, Long> {

    Optional<Coupon> findByCode(String code);

    List<Coupon> findByActive(boolean active);
}
