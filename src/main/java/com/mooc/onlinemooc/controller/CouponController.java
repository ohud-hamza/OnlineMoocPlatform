package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.Coupon;
import com.mooc.onlinemooc.service.CouponService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/coupons")
public class CouponController {

    private final CouponService couponService;

    public CouponController(CouponService couponService) {
        this.couponService = couponService;
    }

    // Get all coupons
    @GetMapping
    public ResponseEntity<List<Coupon>> getAllCoupons() {
        return ResponseEntity.ok(
                couponService.getAllCoupons());
    }

    // Get coupon by ID
    @GetMapping("/{id}")
    public ResponseEntity<Coupon> getCouponById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                couponService.getCouponById(id));
    }

    // Get coupon by code
    @GetMapping("/code/{code}")
    public ResponseEntity<Coupon> getCouponByCode(
            @PathVariable String code) {
        return ResponseEntity.ok(
                couponService.getCouponByCode(code));
    }

    // Get coupons filtered by active flag
    @GetMapping("/active/{active}")
    public ResponseEntity<List<Coupon>> getCouponsByActive(
            @PathVariable boolean active) {
        return ResponseEntity.ok(
                couponService.getCouponsByActive(active));
    }

    // Create a coupon
    @PostMapping
    public ResponseEntity<Coupon> createCoupon(
            @RequestBody Coupon coupon) {
        Coupon createdCoupon =
                couponService.createCoupon(coupon);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdCoupon);
    }

    // Update a coupon
    @PutMapping("/{id}")
    public ResponseEntity<Coupon> updateCoupon(
            @PathVariable Long id,
            @RequestBody Coupon coupon) {
        return ResponseEntity.ok(
                couponService.updateCoupon(id, coupon));
    }

    // Redeem a coupon once
    @PutMapping("/{id}/redeem")
    public ResponseEntity<Coupon> redeemCoupon(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                couponService.redeemCoupon(id));
    }

    // Delete a coupon
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCoupon(
            @PathVariable Long id) {
        couponService.deleteCoupon(id);
        return ResponseEntity.noContent().build();
    }
}
