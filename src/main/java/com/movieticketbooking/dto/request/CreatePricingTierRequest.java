package com.movieticketbooking.dto.request;

import com.movieticketbooking.domain.enums.SeatTier;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CreatePricingTierRequest {

    @NotNull
    private SeatTier tier;

    @NotNull
    @DecimalMin(value = "0.00")
    private BigDecimal markupPercent;

    @NotNull
    @DecimalMin(value = "1.00")
    private BigDecimal weekendMultiplier;
}
