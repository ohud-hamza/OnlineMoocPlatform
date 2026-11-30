package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.Coupon;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.CouponRepository;
import com.mooc.onlinemooc.service.AuditLogService;
import com.mooc.onlinemooc.service.CouponService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CouponServiceImpl implements CouponService {

    private final CouponRepository couponRepository;
    private final AuditLogService auditLogService;

    public CouponServiceImpl(
            CouponRepository couponRepository,
            AuditLogService auditLogService) {
        this.couponRepository = couponRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public Coupon getCouponById(Long id) {
        return couponRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Coupon not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Coupon> getAllCoupons() {
        return couponRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Coupon getCouponByCode(String code) {
        return couponRepository.findByCode(code)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Coupon not found: " + code));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Coupon> getCouponsByActive(boolean active) {
        return couponRepository.findByActive(active);
    }

    @Override
    public Coupon createCoupon(Coupon coupon) {
        Coupon savedCoupon = couponRepository.save(coupon);

        auditLogService.record(
                "COUPON_CREATED",
                "Coupon",
                savedCoupon.getId(),
                "code=" + savedCoupon.getCode()
                        + ", type=" + savedCoupon.getDiscountType()
                        + ", value=" + savedCoupon.getDiscountValue());

        return savedCoupon;
    }

    @Override
    public Coupon updateCoupon(
            Long id,
            Coupon updatedCoupon) {
        Coupon existingCoupon = getCouponById(id);

        String previousCode = existingCoupon.getCode();

        if (updatedCoupon.getCode() != null) {
            existingCoupon.setCode(updatedCoupon.getCode());
        }

        if (updatedCoupon.getDiscountType() != null) {
            existingCoupon.setDiscountType(
                    updatedCoupon.getDiscountType());
        }

        if (updatedCoupon.getDiscountValue() != null) {
            existingCoupon.setDiscountValue(
                    updatedCoupon.getDiscountValue());
        }

        existingCoupon.setStartsAt(updatedCoupon.getStartsAt());
        existingCoupon.setExpiresAt(updatedCoupon.getExpiresAt());
        existingCoupon.setActive(updatedCoupon.isActive());
        existingCoupon.setUsageLimit(
                updatedCoupon.getUsageLimit());

        Coupon savedCoupon =
                couponRepository.save(existingCoupon);

        auditLogService.record(
                "COUPON_UPDATED",
                "Coupon",
                savedCoupon.getId(),
                "code \"" + previousCode + "\" -> \""
                        + savedCoupon.getCode() + "\""
                        + ", active=" + savedCoupon.isActive()
                        + ", usageLimit="
                        + savedCoupon.getUsageLimit());

        return savedCoupon;
    }

    @Override
    public Coupon redeemCoupon(Long id) {
        Coupon existingCoupon = getCouponById(id);

        Integer usageCount = existingCoupon.getUsageCount();

        existingCoupon.setUsageCount(
                usageCount == null ? 1 : usageCount + 1);

        if (existingCoupon.getUsageLimit() != null
                && existingCoupon.getUsageCount()
                        >= existingCoupon.getUsageLimit()) {
            existingCoupon.setActive(false);
        }

        Coupon redeemedCoupon =
                couponRepository.save(existingCoupon);

        auditLogService.record(
                "COUPON_REDEEMED",
                "Coupon",
                redeemedCoupon.getId(),
                "code=" + redeemedCoupon.getCode()
                        + ", usageCount="
                        + redeemedCoupon.getUsageCount()
                        + ", active=" + redeemedCoupon.isActive());

        return redeemedCoupon;
    }

    @Override
    public void deleteCoupon(Long id) {
        Coupon coupon = getCouponById(id);

        String details = "code=" + coupon.getCode()
                + ", usageCount=" + coupon.getUsageCount()
                + ", active=" + coupon.isActive();

        couponRepository.delete(coupon);

        auditLogService.record(
                "COUPON_DELETED",
                "Coupon",
                id,
                details);
    }
}
