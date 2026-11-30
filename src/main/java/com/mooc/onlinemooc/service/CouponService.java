package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.Coupon;

import java.util.List;

public interface CouponService {

    Coupon getCouponById(Long id);

    List<Coupon> getAllCoupons();

    Coupon getCouponByCode(String code);

    List<Coupon> getCouponsByActive(boolean active);

    Coupon createCoupon(Coupon coupon);

    Coupon updateCoupon(
            Long id,
            Coupon updatedCoupon);

    Coupon redeemCoupon(Long id);

    void deleteCoupon(Long id);
}
