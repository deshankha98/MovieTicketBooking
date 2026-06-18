package com.movieticketbooking.service;

import com.movieticketbooking.converter.ModelConverter;
import com.movieticketbooking.domain.enums.Role;
import com.movieticketbooking.domain.model.User;
import com.movieticketbooking.exception.MovieTicketManagementException;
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
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class ConcurrentBookingIntegrationTest {

    @Autowired
    private BookingService bookingService;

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
    private ShowSeatRepository showSeatRepository;

    @Autowired
    private PricingTierRepository pricingTierRepository;

    @Autowired
    private RefundPolicyRepository refundPolicyRepository;

    @Autowired
    private DiscountCodeRepository discountCodeRepository;

    private TestDataFactory.TestCatalog catalog;

    @BeforeEach
    void setUp() {
        TestDataFactory.createUser(userRepository, passwordEncoder, modelConverter, "customerA", Role.CUSTOMER);
        TestDataFactory.createUser(userRepository, passwordEncoder, modelConverter, "customerB", Role.CUSTOMER);
        catalog = TestDataFactory.seedCatalog(
                cityRepository, theaterRepository, seatLayoutRepository, seatRepository,
                showRepository, showSeatRepository, pricingTierRepository,
                refundPolicyRepository, discountCodeRepository, modelConverter
        );
    }

    @Test
    void onlyOneUserCanHoldSameSeatConcurrently() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        AtomicInteger successCount = new AtomicInteger();
        AtomicInteger conflictCount = new AtomicInteger();
        AtomicInteger taskIndex = new AtomicInteger(0);

        Runnable holdTask = () -> {
            int index = taskIndex.getAndIncrement();
            try {
                String username = index == 0 ? "customerA" : "customerB";
                User user = userRepository.findByUsername(username)
                        .map(modelConverter::toModel)
                        .orElseThrow();
                SecurityContextHolder.getContext().setAuthentication(
                        new UsernamePasswordAuthenticationToken(
                                user.getUsername(),
                                "password",
                                List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"))
                        )
                );
                startLatch.await();
                bookingService.holdSeats(catalog.show().getShowID(), List.of(catalog.firstShowSeat().getShowSeatID()));
                successCount.incrementAndGet();
            } catch (MovieTicketManagementException | ObjectOptimisticLockingFailureException
                     | org.springframework.dao.DataIntegrityViolationException ex) {
                conflictCount.incrementAndGet();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                SecurityContextHolder.clearContext();
                doneLatch.countDown();
            }
        };

        executor.submit(holdTask);
        executor.submit(holdTask);
        startLatch.countDown();
        doneLatch.await();
        executor.shutdown();

        assertThat(successCount.get()).isEqualTo(1);
        assertThat(conflictCount.get()).isEqualTo(1);
    }
}
