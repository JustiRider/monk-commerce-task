package com.monkcommerce.task.model;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@Table(name = "coupons")
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CouponType type;

    @Column(unique = true)
    private String code;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String detailsJson;

    @Transient
    private CouponDetails details;

    private LocalDateTime expiresAt;

    private boolean isActive = true;

    public CouponDetails getDetails() {
        if (details == null && detailsJson != null) {
            try {
                this.details = new ObjectMapper().readValue(detailsJson, CouponDetails.class);
            } catch (JsonProcessingException e) {
                e.printStackTrace();
            }
        }
        return details;
    }

    public void setDetails(CouponDetails details) {
        this.details = details;
        try {
            this.detailsJson = new ObjectMapper().writeValueAsString(details);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
    }

    @PrePersist
    @PreUpdate
    private void serializeDetails() {
        if (this.details != null) {
            try {
                this.detailsJson = new ObjectMapper().writeValueAsString(this.details);
            } catch (JsonProcessingException e) {
                throw new RuntimeException("Failed to serialize coupon details", e);
            }
        }
    }

    @PostLoad
    private void deserializeDetails() {
        if (this.detailsJson != null) {
            try {
                this.details = new ObjectMapper().readValue(this.detailsJson, CouponDetails.class);
            } catch (JsonProcessingException e) {
            }
        }
    }
}
