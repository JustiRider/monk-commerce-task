# Monk Commerce Backend Task - Coupon Management API

## Overview
This project is a RESTful API built with Spring Boot to manage and apply various types of discount coupons for an e-commerce platform. It supports Cart-wise, Product-wise, and Buy X Get Y (BxGy) coupon logic.

## Implemented Cases

### 1. Cart-wise Coupons
- **Description**: Applies a discount to the entire cart when the total amount exceeds a certain value.
- **How it works**: The system calculates the total value of items in the cart. If this total is greater than or equal to the defined `threshold`, a percentage discount (`discount`) is applied to the total cart value.
- **Example**: "10% off on orders above Rs. 100".

### 2. Product-wise Coupons
- **Description**: Applies a discount to specific products within the cart.
- **How it works**: The system iterates through the cart items. If an item matches the `product_id` specified in the coupon, the discount percentage is applied to that item's total cost.
- **Example**: "20% off on Product A".

### 3. BxGy (Buy X Get Y) Coupons
- **Description**: "Buy X, Get Y" promotions with a repetition limit.
- **How it works**: 
    1. The system checks if the cart contains the required quantity of "Buy" products.
    2. It calculates how many sets of the deal are satisfied (e.g., if you have 4 items and the deal is "Buy 2", you satisfy it 2 times).
    3. It caps this number by the `repetition_limit`.
    4. It then applies a discount equal to the price of the "Get" products for the number of valid sets.
- **Assumption**: The "Get" items must be present in the cart to be discounted. The system effectively makes them free by applying a discount equal to their cost.

## Unimplemented Cases
- **Coupon Stacking**:
    - **Reason**: To keep the complexity manageable within the timeframe.
    - **Description**: Currently, only one coupon is applied per request. Implementing logic to stack coupons (e.g., 10% off cart + Buy 1 Get 1) requires complex precedence rules and conflict resolution strategies.
- **Product Exclusions**:
    - **Reason**: Constraint management for Cart-wise coupons.
    - **Description**: Coupons that apply to the cart but exclude specific items (e.g., "10% storewide except Electronics") are not implemented.
- **Dynamic "Add to Cart" for BxGy**:
    - **Reason**: Focus was on discount calculation logic.
    - **Description**: The system does not automatically add the free "Get" item to the cart if it's missing. It assumes the user has added all necessary items.

## Limitations
1. **JSON Storage for Details**: 
   - Coupon specifics (thresholds, limits, product IDs) are stored as a JSON blob (`detailsJson`). This design provides flexibility for different coupon structures but limits the ability to perform efficient SQL queries based on these inner fields (e.g., "Find all coupons valid for Product X").
2. **Scalability**: 
   - The application uses an in-memory H2 database, which is not suitable for production persistence.
   - No concurrency control (optimistic locking) is implemented for high-traffic coupon modifications.
3. **Data Validation**: 
   - Extensive validation (e.g., ensuring product IDs exist in a Product catalog) is mocked/skipped as there is no external Product Service connected.

## Assumptions
- **Unit Consistency**: All prices and discounts are assumed to be in the same currency unit.
- **Product Validity**: It is assumed that any `product_id` provided in the request corresponds to a valid product; the system does not validate against a product table.
- **Discount Cap**: For BxGy, the discount is strictly applied to the "Get" items. If the repetition limit allows for 2 free items but the cart only has 1, only 1 is discounted.

## Technology Stack
- Java 11
- Spring Boot 2.7.17
- Maven
- H2 Database
