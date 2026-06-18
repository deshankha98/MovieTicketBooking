package com.movieticketbooking.domain.model;

import com.movieticketbooking.domain.enums.SeatTier;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PricingTier {

    private String pricingTierID;
    private Theater theater;
    private SeatTier tier;
    private BigDecimal markupPercent;
    private BigDecimal weekendMultiplier;
}
