package com.movieticketbooking.service.pricing;

import com.movieticketbooking.domain.enums.DiscountType;
import com.movieticketbooking.domain.enums.SeatTier;
import com.movieticketbooking.domain.model.DiscountCode;
import com.movieticketbooking.domain.model.Seat;
import com.movieticketbooking.domain.model.Show;
import com.movieticketbooking.domain.model.Theater;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.movieticketbooking.converter.ModelConverter;
import com.movieticketbooking.domain.entity.StoredDiscountCode;
import com.movieticketbooking.domain.entity.StoredPricingTier;
import com.movieticketbooking.repository.DiscountCodeRepository;
import com.movieticketbooking.repository.PricingTierRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PricingServiceTest {

    private static final String THEATER_ID = "33333333-3333-3333-3333-333333333333";

    @Mock
    private PricingTierRepository pricingTierRepository;

    @Mock
    private DiscountCodeRepository discountCodeRepository;

    @Mock
    private ModelConverter modelConverter;

    @InjectMocks
    private PricingService pricingService;

    private Show show;
    private Seat regularSeat;

    @BeforeEach
    void setUp() {
        Theater theater = Theater.builder().theaterID(THEATER_ID).name("Test").build();

        show = Show.builder()
                .theater(theater)
                .basePrice(new BigDecimal("100.00"))
                .startTime(LocalDateTime.of(2026, 6, 20, 18, 0))
                .build();

        regularSeat = Seat.builder().tier(SeatTier.REGULAR).build();

        StoredPricingTier tier = StoredPricingTier.builder()
                .markupPercent(BigDecimal.ZERO)
                .weekendMultiplier(new BigDecimal("1.25"))
                .build();

        when(pricingTierRepository.findByTheater_TheaterIDAndTier(eq(THEATER_ID), eq(SeatTier.REGULAR)))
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
        StoredDiscountCode storedDiscountCode = StoredDiscountCode.builder()
                .code("SAVE10")
                .discountType(DiscountType.PERCENTAGE)
                .value(new BigDecimal("10.00"))
                .validFrom(LocalDateTime.now().minusDays(1))
                .validTo(LocalDateTime.now().plusDays(1))
                .maxUses(5)
                .currentUses(0)
                .active(true)
                .build();

        DiscountCode discountCode = DiscountCode.builder()
                .code("SAVE10")
                .discountType(DiscountType.PERCENTAGE)
                .value(new BigDecimal("10.00"))
                .validFrom(LocalDateTime.now().minusDays(1))
                .validTo(LocalDateTime.now().plusDays(1))
                .maxUses(5)
                .currentUses(0)
                .active(true)
                .build();

        when(discountCodeRepository.findByCodeIgnoreCase("SAVE10")).thenReturn(Optional.of(storedDiscountCode));
        when(modelConverter.toModel(storedDiscountCode)).thenReturn(discountCode);

        PricingService.PriceBreakdown breakdown = pricingService.calculatePrice(show, List.of(regularSeat), "SAVE10");

        assertThat(breakdown.getDiscountAmount()).isEqualByComparingTo("12.50");
        assertThat(breakdown.getTotal()).isEqualByComparingTo("112.50");
    }
}
