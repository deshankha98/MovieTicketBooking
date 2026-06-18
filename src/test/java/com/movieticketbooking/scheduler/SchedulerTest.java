package com.movieticketbooking.scheduler;

import com.movieticketbooking.converter.ModelConverter;
import com.movieticketbooking.domain.enums.Role;
import com.movieticketbooking.domain.enums.ShowSeatStatus;
import com.movieticketbooking.domain.model.ShowSeat;
import com.movieticketbooking.domain.model.User;
import com.movieticketbooking.repository.CityRepository;
import com.movieticketbooking.repository.DiscountCodeRepository;
import com.movieticketbooking.repository.PricingTierRepository;
import com.movieticketbooking.repository.RefundPolicyRepository;
import com.movieticketbooking.repository.SeatLayoutRepository;
import com.movieticketbooking.repository.SeatRepository;
import com.movieticketbooking.repository.ShowRepository;
import com.movieticketbooking.repository.ShowSeatRepository;
import com.movieticketbooking.repository.TheaterRepository;
import com.movieticketbooking.repository.UserRepository;
import com.movieticketbooking.support.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class SchedulerTest {

    @Autowired
    private Scheduler scheduler;

    @Autowired
    private ShowSeatRepository showSeatRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ModelConverter modelConverter;

    @Autowired
    private CityRepository cityRepository;

    @Autowired
    private TheaterRepository theaterRepository;

    @Autowired
    private SeatLayoutRepository seatLayoutRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private PricingTierRepository pricingTierRepository;

    @Autowired
    private RefundPolicyRepository refundPolicyRepository;

    @Autowired
    private DiscountCodeRepository discountCodeRepository;

    private ShowSeat showSeat;
    private User customer;

    @BeforeEach
    void setUp() {
        customer = TestDataFactory.createUser(userRepository, passwordEncoder, modelConverter, "hold-user", Role.CUSTOMER);
        var catalog = TestDataFactory.seedCatalog(
                cityRepository, theaterRepository, seatLayoutRepository, seatRepository,
                showRepository, showSeatRepository, pricingTierRepository,
                refundPolicyRepository, discountCodeRepository, modelConverter
        );
        showSeat = ShowSeat.builder()
                .showSeatID(catalog.firstShowSeat().getShowSeatID())
                .show(catalog.show())
                .seat(catalog.firstShowSeat().getSeat())
                .status(ShowSeatStatus.HELD)
                .heldByBookingID("test-booking-id")
                .holdExpiresAt(LocalDateTime.now().minusMinutes(1))
                .version(catalog.firstShowSeat().getVersion())
                .build();
        showSeatRepository.saveAndFlush(modelConverter.toStored(showSeat));
    }

    @Test
    void releasesExpiredHolds() {
        scheduler.releaseExpiredHolds();

        ShowSeat updated = modelConverter.toModelWithSeat(
                showSeatRepository.findById(showSeat.getShowSeatID()).orElseThrow());
        assertThat(updated.getStatus()).isEqualTo(ShowSeatStatus.AVAILABLE);
        assertThat(updated.getHeldByBookingID()).isNull();
        assertThat(updated.getHoldExpiresAt()).isNull();
    }
}
