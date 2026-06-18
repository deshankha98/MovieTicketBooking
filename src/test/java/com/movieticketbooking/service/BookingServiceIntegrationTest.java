package com.movieticketbooking.service;

import com.movieticketbooking.converter.ModelConverter;
import com.movieticketbooking.domain.enums.BookingStatus;
import com.movieticketbooking.domain.enums.Role;
import com.movieticketbooking.domain.enums.ShowSeatStatus;
import com.movieticketbooking.domain.model.Booking;
import com.movieticketbooking.domain.model.Payment;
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

    private User customer;
    private TestDataFactory.TestCatalog catalog;

    @BeforeEach
    void setUp() {
        customer = TestDataFactory.createUser(userRepository, passwordEncoder, modelConverter, "customer1", Role.CUSTOMER);
        catalog = TestDataFactory.seedCatalog(
                cityRepository, theaterRepository, seatLayoutRepository, seatRepository,
                showRepository, showSeatRepository, pricingTierRepository,
                refundPolicyRepository, discountCodeRepository, modelConverter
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
                catalog.show().getShowID(),
                List.of(catalog.firstShowSeat().getShowSeatID())
        );

        assertThat(heldBooking.getStatus()).isEqualTo(BookingStatus.PENDING_PAYMENT);
        assertThat(heldBooking.getHoldExpiresAt()).isNotNull();

        // payment completed
        Payment payment = bookingService.payForBooking(
                heldBooking.getBookingID(),
                catalog.discountCode().getCode(),
                "CARD"
        );
        Booking confirmationPendingBooking = bookingService.getBooking(heldBooking.getBookingID());
        assertThat(confirmationPendingBooking.getStatus()).isEqualTo(BookingStatus.PAYMENT_COMPLETED);
        assertThat(confirmationPendingBooking.getDiscountCode()).isNotNull();
        assertThat(confirmationPendingBooking.getDiscountCode().getCode()).isEqualTo(catalog.discountCode().getCode());

        Booking confirmedBooking = bookingService.confirmBooking(
                heldBooking.getBookingID()
        );

        assertThat(confirmedBooking.getStatus()).isEqualTo(BookingStatus.CONFIRMED);

        ShowSeat bookedSeat = bookingService.getShowSeatMap(catalog.show().getShowID()).stream()
                .filter(seat -> seat.getShowSeatID().equals(catalog.firstShowSeat().getShowSeatID()))
                .findFirst()
                .orElseThrow();
        assertThat(bookedSeat.getStatus()).isEqualTo(ShowSeatStatus.BOOKED);

        Booking cancelledBooking = bookingService.cancelBooking(confirmedBooking.getBookingID());
        assertThat(cancelledBooking.getStatus()).isEqualTo(BookingStatus.CANCELLED);
        assertThat(cancelledBooking.getRefundAmount()).isNotNull();
    }
}
