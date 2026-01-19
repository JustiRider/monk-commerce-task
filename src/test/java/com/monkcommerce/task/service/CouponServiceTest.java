package com.monkcommerce.task.service;

import com.monkcommerce.task.dto.CartDto;
import com.monkcommerce.task.model.Coupon;
import com.monkcommerce.task.model.CouponDetails;
import com.monkcommerce.task.model.CouponType;
import com.monkcommerce.task.repository.CouponRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

class CouponServiceTest {

    @Mock
    private CouponRepository couponRepository;

    @InjectMocks
    private CouponService couponService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCartWiseCoupon() {
        // Coupon: 10% off on orders above 100
        Coupon coupon = new Coupon();
        coupon.setId(1L);
        coupon.setType(CouponType.CART_WISE);
        CouponDetails details = new CouponDetails();
        details.setThreshold(100.0);
        details.setDiscount(10.0);
        coupon.setDetails(details);

        when(couponRepository.findById(1L)).thenReturn(java.util.Optional.of(coupon));

        // Cart: Total 200
        CartDto.Cart cart = new CartDto.Cart();
        CartDto.CartItem item = new CartDto.CartItem(1L, 2, 100.0, 0.0);
        cart.setItems(Collections.singletonList(item));

        CartDto.Cart result = couponService.applyCoupon(1L, cart);

        assertEquals(20.0, result.getTotal_discount()); // 10% of 200 = 20
        assertEquals(180.0, result.getFinal_price());
    }

    @Test
    void testProductWiseCoupon() {
        // Coupon: 20% off on Product 1
        Coupon coupon = new Coupon();
        coupon.setId(2L);
        coupon.setType(CouponType.PRODUCT_WISE);
        CouponDetails details = new CouponDetails();
        details.setProductId(1L);
        details.setDiscount(20.0);
        coupon.setDetails(details);

        when(couponRepository.findById(2L)).thenReturn(java.util.Optional.of(coupon));

        // Cart: 2 of Prod 1 (100 each), 1 of Prod 2 (50)
        CartDto.Cart cart = new CartDto.Cart();
        CartDto.CartItem item1 = new CartDto.CartItem(1L, 2, 100.0, 0.0);
        CartDto.CartItem item2 = new CartDto.CartItem(2L, 1, 50.0, 0.0);
        cart.setItems(Arrays.asList(item1, item2));

        CartDto.Cart result = couponService.applyCoupon(2L, cart);

        // Discount: 20% of (2 * 100) = 40. Prod 2 no discount.
        assertEquals(40.0, result.getTotal_discount());
        assertEquals(210.0, result.getFinal_price()); // 250 - 40
    }

    @Test
    void testBxGyCoupon() {
        // Coupon: Buy 2 of Prod 1, Get 1 of Prod 2. Limit 1.
        Coupon coupon = new Coupon();
        coupon.setId(3L);
        coupon.setType(CouponType.BXGY);
        CouponDetails details = new CouponDetails();

        CouponDetails.ProductQuantity buy = new CouponDetails.ProductQuantity();
        buy.setProductId(1L);
        buy.setQuantity(2);
        details.setBuyProducts(Collections.singletonList(buy));

        CouponDetails.ProductQuantity get = new CouponDetails.ProductQuantity();
        get.setProductId(2L);
        get.setQuantity(1);
        details.setGetProducts(Collections.singletonList(get));

        details.setRepetitionLimit(1);
        coupon.setDetails(details);

        when(couponRepository.findById(3L)).thenReturn(java.util.Optional.of(coupon));

        // Cart: 4 of Prod 1 (matched buy), 2 of Prod 2 (matched get)
        // Buy 4 P1 (satisfies 2x, but limit 1). Get 1 P2 free.
        CartDto.Cart cart = new CartDto.Cart();
        CartDto.CartItem item1 = new CartDto.CartItem(1L, 4, 50.0, 0.0);
        CartDto.CartItem item2 = new CartDto.CartItem(2L, 2, 30.0, 0.0); // 30 each
        cart.setItems(Arrays.asList(item1, item2));

        CartDto.Cart result = couponService.applyCoupon(3L, cart);

        // Expect discount on 1 unit of Prod 2 = 30.0
        assertEquals(30.0, result.getTotal_discount());
        assertEquals(230.0, result.getFinal_price()); // (200 + 60) - 30 = 230
    }
}
