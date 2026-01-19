package com.monkcommerce.task.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

public class CartDto {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CartRequest {
        private Cart cart;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Cart {
        private List<CartItem> items = new ArrayList<>();
        private Double total_price;
        private Double total_discount;
        private Double final_price;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CartItem {
        private Long product_id;
        private Integer quantity;
        private Double price;
        private Double total_discount;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ApplicableCouponResponse {
        private List<ApplicableCoupon> applicable_coupons;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ApplicableCoupon {
        private Long coupon_id;
        private String type;
        private Double discount;
    }
}
