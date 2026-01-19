package com.monkcommerce.task.controller;

import com.monkcommerce.task.dto.CartDto;
import com.monkcommerce.task.model.Coupon;
import com.monkcommerce.task.service.CouponService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class CouponController {

    @Autowired
    private CouponService couponService;

    @PostMapping("/coupons")
    public ResponseEntity<Coupon> createCoupon(@RequestBody Coupon coupon) {
        return ResponseEntity.ok(couponService.createCoupon(coupon));
    }

    @GetMapping("/coupons")
    public ResponseEntity<List<Coupon>> getAllCoupons() {
        return ResponseEntity.ok(couponService.getAllCoupons());
    }

    @GetMapping("/coupons/{id}")
    public ResponseEntity<Coupon> getCouponById(@PathVariable Long id) {
        return ResponseEntity.ok(couponService.getCouponById(id));
    }

    @PutMapping("/coupons/{id}")
    public ResponseEntity<Coupon> updateCoupon(@PathVariable Long id, @RequestBody Coupon coupon) {
        return ResponseEntity.ok(couponService.updateCoupon(id, coupon));
    }

    @DeleteMapping("/coupons/{id}")
    public ResponseEntity<Void> deleteCoupon(@PathVariable Long id) {
        couponService.deleteCoupon(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/applicable-coupons")
    public ResponseEntity<CartDto.ApplicableCouponResponse> getApplicableCoupons(
            @RequestBody CartDto.CartRequest request) {
        List<CartDto.ApplicableCoupon> applicable = couponService.getApplicableCoupons(request.getCart());
        return ResponseEntity.ok(new CartDto.ApplicableCouponResponse(applicable));
    }

    @PostMapping("/apply-coupon/{id}")
    public ResponseEntity<CartDto.CartRequest> applyCoupon(@PathVariable Long id,
            @RequestBody CartDto.CartRequest request) {
        CartDto.Cart updatedCart = couponService.applyCoupon(id, request.getCart());
        return ResponseEntity.ok(new CartDto.CartRequest(updatedCart));
    }
}
