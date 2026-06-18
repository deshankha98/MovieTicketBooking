package com.movieticketbooking.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class ExpiryByTimeRefundPolicy extends RefundPolicy {

    private int minHoursBeforeShow;
    private BigDecimal refundPercentage;
}
