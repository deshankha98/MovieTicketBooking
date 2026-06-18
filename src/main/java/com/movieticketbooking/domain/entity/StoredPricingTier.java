package com.movieticketbooking.domain.entity;

import com.movieticketbooking.domain.enums.SeatTier;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "pricing_tiers", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"theater_id", "tier"})
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StoredPricingTier {

    @Id
    @Column(name = "pricing_tier_id", nullable = false, unique = true, length = 36)
    private String pricingTierID;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "theater_id", nullable = false)
    private StoredTheater theater;

    @Enumerated(EnumType.STRING)
    @Column(name = "tier", nullable = false, length = 20)
    private SeatTier tier;

    @Column(name = "markup_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal markupPercent;

    @Column(name = "weekend_multiplier", nullable = false, precision = 5, scale = 2)
    private BigDecimal weekendMultiplier;
}
