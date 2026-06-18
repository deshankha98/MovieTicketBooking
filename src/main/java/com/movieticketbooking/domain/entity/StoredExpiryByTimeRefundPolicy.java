package com.movieticketbooking.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("EXPIRY_BY_TIME")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class StoredExpiryByTimeRefundPolicy extends StoredRefundPolicy {

    @Column(name = "min_hours_before_show")
    private int minHoursBeforeShow;

    @Column(name = "refund_percent", precision = 5, scale = 2)
    private BigDecimal refundPercentage;
}
