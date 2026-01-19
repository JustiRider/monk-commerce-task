package com.monkcommerce.task.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
public class CouponDetails {
    private Double threshold;
    @JsonProperty("discount")
    private Double discount;

    @JsonProperty("product_id")
    private Long productId;

    @JsonProperty("buy_products")
    private List<ProductQuantity> buyProducts;

    @JsonProperty("get_products")
    private List<ProductQuantity> getProducts;

    @JsonProperty("repetition_limit")
    private Integer repetitionLimit;

    @Data
    public static class ProductQuantity {
        @JsonProperty("product_id")
        private Long productId;
        private Integer quantity;
    }
}
