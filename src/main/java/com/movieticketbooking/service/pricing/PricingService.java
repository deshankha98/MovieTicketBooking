package com.movieticketbooking.service.pricing;

import com.movieticketbooking.domain.entity.DiscountCode;
import com.movieticketbooking.domain.entity.PricingTier;
import com.movieticketbooking.domain.entity.Seat;
import com.movieticketbooking.domain.entity.Show;
import com.movieticketbooking.domain.enums.DiscountType;
import com.movieticketbooking.domain.enums.SeatTier;
import com.movieticketbooking.exception.InvalidDiscountCodeException;
import com.movieticketbooking.repository.DiscountCodeRepository;
import com.movieticketbooking.repository.PricingTierRepository;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static java.math.RoundingMode.HALF_UP;

@Component
@RequiredArgsConstructor
public class PricingService {

    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal DEFAULT_WEEKEND_MULTIPLIER = new BigDecimal("1.25");
    private static final BigDecimal DEFAULT_PREMIUM_MARKUP = new BigDecimal("20.00");

    private final PricingTierRepository pricingTierRepository;
    private final DiscountCodeRepository discountCodeRepository;

    public PriceBreakdown calculatePrice(Show show, List<Seat> seats, String discountCodeValue) {
        BigDecimal subtotal = seats.stream()
                .map(seat -> calculateSeatPrice(show, seat))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        DiscountCode discountCode = resolveDiscountCode(discountCodeValue);
        BigDecimal discountAmount = calculateDiscount(subtotal, discountCode);
        BigDecimal total = subtotal.subtract(discountAmount).max(BigDecimal.ZERO).setScale(2, HALF_UP);

        return new PriceBreakdown(subtotal, discountAmount, total, discountCode);
    }

    public DiscountCode resolveAndValidateDiscountCode(String discountCodeValue) {
        return resolveDiscountCode(discountCodeValue);
    }

    private BigDecimal calculateSeatPrice(Show show, Seat seat) {
        BigDecimal basePrice = show.getBasePrice();
        PricingTier tierConfig = pricingTierRepository
                .findByTheaterIdAndTier(show.getTheater().getId(), seat.getTier())
                .orElse(null);

        BigDecimal markupPercent = tierConfig != null ? tierConfig.getMarkupPercent()
                : (seat.getTier() == SeatTier.PREMIUM ? DEFAULT_PREMIUM_MARKUP : BigDecimal.ZERO);
        BigDecimal weekendMultiplier = tierConfig != null ? tierConfig.getWeekendMultiplier()
                : DEFAULT_WEEKEND_MULTIPLIER;

        BigDecimal tierPrice = basePrice.add(basePrice.multiply(markupPercent).divide(HUNDRED, 4, HALF_UP));

        if (isWeekend(show.getStartTime())) {
            tierPrice = tierPrice.multiply(weekendMultiplier).setScale(2, HALF_UP);
        }

        return tierPrice.setScale(2, HALF_UP);
    }

    private boolean isWeekend(LocalDateTime startTime) {
        DayOfWeek day = startTime.getDayOfWeek();
        return day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
    }

    private DiscountCode resolveDiscountCode(String discountCodeValue) {
        if (discountCodeValue == null || discountCodeValue.isBlank()) {
            return null;
        }

        DiscountCode discountCode = discountCodeRepository.findByCodeIgnoreCase(discountCodeValue.trim())
                .orElseThrow(() -> new InvalidDiscountCodeException("Discount code not found: " + discountCodeValue));

        LocalDateTime now = LocalDateTime.now();
        if (!discountCode.isActive()
                || now.isBefore(discountCode.getValidFrom())
                || now.isAfter(discountCode.getValidTo())
                || discountCode.getCurrentUses() >= discountCode.getMaxUses()) {
            throw new InvalidDiscountCodeException("Discount code is not valid or has expired.");
        }

        return discountCode;
    }

    private BigDecimal calculateDiscount(BigDecimal subtotal, DiscountCode discountCode) {
        if (discountCode == null) {
            return BigDecimal.ZERO;
        }

        if (discountCode.getDiscountType() == DiscountType.PERCENTAGE) {
            return subtotal.multiply(discountCode.getValue())
                    .divide(HUNDRED, 2, HALF_UP);
        }

        return discountCode.getValue().min(subtotal).setScale(2, HALF_UP);
    }

    @Getter
    public static class PriceBreakdown {
        private final BigDecimal subtotal;
        private final BigDecimal discountAmount;
        private final BigDecimal total;
        private final DiscountCode discountCode;

        public PriceBreakdown(BigDecimal subtotal, BigDecimal discountAmount, BigDecimal total, DiscountCode discountCode) {
            this.subtotal = subtotal;
            this.discountAmount = discountAmount;
            this.total = total;
            this.discountCode = discountCode;
        }

        public Optional<DiscountCode> getDiscountCodeOptional() {
            return Optional.ofNullable(discountCode);
        }
    }
}
