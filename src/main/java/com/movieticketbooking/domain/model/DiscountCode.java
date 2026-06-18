package com.movieticketbooking.domain.model;

import com.movieticketbooking.domain.enums.DiscountType;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DiscountCode {
    private String discountCodeID;
    private String code;
    private DiscountType discountType;
    private BigDecimal value;
    private LocalDateTime validFrom;
    private LocalDateTime validTo;
    private int maxUses;
    private int currentUses;
    private boolean active;
}
