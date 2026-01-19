package com.monkcommerce.task.service;

import com.monkcommerce.task.dto.CartDto;
import com.monkcommerce.task.model.Coupon;
import com.monkcommerce.task.model.CouponDetails;
import com.monkcommerce.task.model.CouponType;
import com.monkcommerce.task.repository.CouponRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CouponService {

    @Autowired
    private CouponRepository couponRepository;

    public Coupon createCoupon(Coupon coupon) {
        return couponRepository.save(coupon);
    }

    public List<Coupon> getAllCoupons() {
        return couponRepository.findAll();
    }

    public Coupon getCouponById(Long id) {
        return couponRepository.findById(id).orElseThrow(() -> new RuntimeException("Coupon not found"));
    }

    public Coupon updateCoupon(Long id, Coupon couponDetails) {
        Coupon coupon = getCouponById(id);
        coupon.setCode(couponDetails.getCode());
        coupon.setType(couponDetails.getType());
        coupon.setDetails(couponDetails.getDetails());
        coupon.setActive(couponDetails.isActive());
        coupon.setExpiresAt(couponDetails.getExpiresAt());
        return couponRepository.save(coupon);
    }

    public void deleteCoupon(Long id) {
        couponRepository.deleteById(id);
    }

    public List<CartDto.ApplicableCoupon> getApplicableCoupons(CartDto.Cart cart) {
        List<Coupon> allCoupons = couponRepository.findAll();
        List<CartDto.ApplicableCoupon> applicable = new ArrayList<>();

        for (Coupon coupon : allCoupons) {
            if (!coupon.isActive())
                continue;
            if (coupon.getExpiresAt() != null && coupon.getExpiresAt().isBefore(java.time.LocalDateTime.now()))
                continue;

            double discount = calculateDiscount(coupon, cart);
            if (discount > 0) {
                applicable.add(new CartDto.ApplicableCoupon(coupon.getId(), coupon.getType().toString(), discount));
            }
        }
        return applicable;
    }

    public CartDto.Cart applyCoupon(Long couponId, CartDto.Cart cart) {
        Coupon coupon = getCouponById(couponId);

        // Reset discounts
        cart.getItems().forEach(item -> item.setTotal_discount(0.0));

        double discount = calculateDiscount(coupon, cart);

        // Populate totals
        double totalPrice = cart.getItems().stream().mapToDouble(i -> i.getPrice() * i.getQuantity()).sum();
        cart.setTotal_price(totalPrice);
        cart.setTotal_discount(discount);
        cart.setFinal_price(totalPrice - discount);

        return cart;
    }

    private double calculateDiscount(Coupon coupon, CartDto.Cart cart) {
        CouponDetails details = coupon.getDetails();
        if (details == null)
            return 0.0;

        switch (coupon.getType()) {
            case CART_WISE:
                double cartTotal = cart.getItems().stream().mapToDouble(i -> i.getPrice() * i.getQuantity()).sum();
                if (details.getThreshold() != null && cartTotal >= details.getThreshold()) {
                    return cartTotal * (details.getDiscount() / 100.0);
                }
                break;
            case PRODUCT_WISE:
                double productDiscount = 0;
                for (CartDto.CartItem item : cart.getItems()) {
                    if (item.getProduct_id().equals(details.getProductId())) {
                        double itemTotal = item.getPrice() * item.getQuantity();
                        double d = itemTotal * (details.getDiscount() / 100.0);
                        item.setTotal_discount(d);
                        productDiscount += d;
                    }
                }
                return productDiscount;
            case BXGY:
                return calculateBxGyDiscount(details, cart);
        }
        return 0.0;
    }

    private double calculateBxGyDiscount(CouponDetails details, CartDto.Cart cart) {
        List<CouponDetails.ProductQuantity> buyProducts = details.getBuyProducts();
        List<CouponDetails.ProductQuantity> getProducts = details.getGetProducts();
        int repLimit = details.getRepetitionLimit();

        int maxApplications = Integer.MAX_VALUE;

        Map<Long, Integer> cartQuantities = cart.getItems().stream()
                .collect(Collectors.toMap(CartDto.CartItem::getProduct_id, CartDto.CartItem::getQuantity));

        for (CouponDetails.ProductQuantity buyReq : buyProducts) {
            int cartQty = cartQuantities.getOrDefault(buyReq.getProductId(), 0);
            if (cartQty < buyReq.getQuantity()) {
                return 0.0;
            }
            int possibleApps = cartQty / buyReq.getQuantity();
            maxApplications = Math.min(maxApplications, possibleApps);
        }

        if (maxApplications == 0)
            return 0.0;

        int actualApplications = Math.min(maxApplications, repLimit);

        double totalDiscount = 0.0;

        for (CouponDetails.ProductQuantity getReq : getProducts) {
            long targetId = getReq.getProductId();
            int freeQtyPerApp = getReq.getQuantity();
            int totalFreeQty = freeQtyPerApp * actualApplications;

            for (CartDto.CartItem item : cart.getItems()) {
                if (item.getProduct_id().equals(targetId)) {
                    int discountableQty = Math.min(item.getQuantity(), totalFreeQty);
                    double discountAmount = discountableQty * item.getPrice();
                    item.setTotal_discount(discountAmount);
                    totalDiscount += discountAmount;
                }
            }
        }

        return totalDiscount;
    }
}
