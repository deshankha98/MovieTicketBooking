package com.movieticketbooking.service;

import com.movieticketbooking.domain.entity.Booking;
import com.movieticketbooking.domain.entity.ShowSeat;
import com.movieticketbooking.domain.entity.User;
import com.movieticketbooking.domain.enums.BookingStatus;
import com.movieticketbooking.domain.enums.Role;
import com.movieticketbooking.domain.enums.ShowSeatStatus;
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
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class BookingServiceIntegrationTest {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private ShowSeatRepository showSeatRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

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

    private User customer;
    private TestDataFactory.TestCatalog catalog;

    @BeforeEach
    void setUp() {
        customer = TestDataFactory.createUser(userRepository, passwordEncoder, "customer1", Role.CUSTOMER);
        catalog = TestDataFactory.seedCatalog(
                cityRepository, theaterRepository, seatLayoutRepository, seatRepository,
                showRepository, showSeatRepository, pricingTierRepository,
                refundPolicyRepository, discountCodeRepository
        );

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        customer.getUsername(),
                        "password",
                        List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"))
                )
        );
    }

    @Test
    void holdConfirmAndCancelBookingFlow() {
        Booking heldBooking = bookingService.holdSeats(
                catalog.show().getId(),
                List.of(catalog.firstShowSeat().getId())
        );

        assertThat(heldBooking.getStatus()).isEqualTo(BookingStatus.PENDING_PAYMENT);
        assertThat(heldBooking.getHoldExpiresAt()).isNotNull();

        Booking confirmedBooking = bookingService.confirmBooking(
                heldBooking.getId(),
                catalog.discountCode().getCode(),
                "CARD"
        );

        assertThat(confirmedBooking.getStatus()).isEqualTo(BookingStatus.CONFIRMED);

        ShowSeat bookedSeat = showSeatRepository.findById(catalog.firstShowSeat().getId()).orElseThrow();
        assertThat(bookedSeat.getStatus()).isEqualTo(ShowSeatStatus.BOOKED);

        Booking cancelledBooking = bookingService.cancelBooking(confirmedBooking.getId());
        assertThat(cancelledBooking.getStatus()).isEqualTo(BookingStatus.CANCELLED);
        assertThat(cancelledBooking.getRefundAmount()).isNotNull();
    }
}
