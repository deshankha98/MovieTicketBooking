package com.movieticketbooking.service.pricing;

import com.movieticketbooking.domain.entity.DiscountCode;
import com.movieticketbooking.domain.entity.PricingTier;
import com.movieticketbooking.domain.entity.Seat;
import com.movieticketbooking.domain.entity.Show;
import com.movieticketbooking.domain.entity.Theater;
import com.movieticketbooking.domain.enums.DiscountType;
import com.movieticketbooking.domain.enums.SeatTier;
import com.movieticketbooking.repository.DiscountCodeRepository;
import com.movieticketbooking.repository.PricingTierRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PricingServiceTest {

    @Mock
    private PricingTierRepository pricingTierRepository;

    @Mock
    private DiscountCodeRepository discountCodeRepository;

    @InjectMocks
    private PricingService pricingService;

    private Show show;
    private Seat regularSeat;

    @BeforeEach
    void setUp() {
        Theater theater = new Theater();
        theater.setId(1L);

        show = new Show();
        show.setTheater(theater);
        show.setBasePrice(new BigDecimal("100.00"));
        show.setStartTime(LocalDateTime.of(2026, 6, 20, 18, 0));

        regularSeat = new Seat();
        regularSeat.setTier(SeatTier.REGULAR);

        PricingTier tier = new PricingTier();
        tier.setMarkupPercent(BigDecimal.ZERO);
        tier.setWeekendMultiplier(new BigDecimal("1.25"));

        when(pricingTierRepository.findByTheaterIdAndTier(eq(1L), eq(SeatTier.REGULAR)))
                .thenReturn(Optional.of(tier));
    }

    @Test
    void appliesWeekendMultiplierForSaturdayShow() {
        PricingService.PriceBreakdown breakdown = pricingService.calculatePrice(show, List.of(regularSeat), null);

        assertThat(breakdown.getSubtotal()).isEqualByComparingTo("125.00");
        assertThat(breakdown.getTotal()).isEqualByComparingTo("125.00");
    }

    @Test
    void appliesPercentageDiscountCode() {
        DiscountCode discountCode = new DiscountCode();
        discountCode.setCode("SAVE10");
        discountCode.setDiscountType(DiscountType.PERCENTAGE);
        discountCode.setValue(new BigDecimal("10.00"));
        discountCode.setValidFrom(LocalDateTime.now().minusDays(1));
        discountCode.setValidTo(LocalDateTime.now().plusDays(1));
        discountCode.setMaxUses(5);
        discountCode.setCurrentUses(0);
        discountCode.setActive(true);

        when(discountCodeRepository.findByCodeIgnoreCase("SAVE10")).thenReturn(Optional.of(discountCode));

        PricingService.PriceBreakdown breakdown = pricingService.calculatePrice(show, List.of(regularSeat), "SAVE10");

        assertThat(breakdown.getDiscountAmount()).isEqualByComparingTo("12.50");
        assertThat(breakdown.getTotal()).isEqualByComparingTo("112.50");
    }
}
