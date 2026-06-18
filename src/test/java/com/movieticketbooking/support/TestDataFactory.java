package com.movieticketbooking.support;

import com.movieticketbooking.domain.entity.City;
import com.movieticketbooking.domain.entity.DiscountCode;
import com.movieticketbooking.domain.entity.PricingTier;
import com.movieticketbooking.domain.entity.RefundPolicy;
import com.movieticketbooking.domain.entity.Seat;
import com.movieticketbooking.domain.entity.SeatLayout;
import com.movieticketbooking.domain.entity.Show;
import com.movieticketbooking.domain.entity.ShowSeat;
import com.movieticketbooking.domain.entity.Theater;
import com.movieticketbooking.domain.entity.User;
import com.movieticketbooking.domain.enums.DiscountType;
import com.movieticketbooking.domain.enums.Role;
import com.movieticketbooking.domain.enums.SeatTier;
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
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

public final class TestDataFactory {

    private TestDataFactory() {
    }

    public static User createUser(UserRepository userRepository, PasswordEncoder passwordEncoder,
                                  String username, Role role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(username));
        user.setEmail(username + "@test.com");
        user.setRole(role);
        return userRepository.save(user);
    }

    public static TestCatalog seedCatalog(CityRepository cityRepository,
                                          TheaterRepository theaterRepository,
                                          SeatLayoutRepository seatLayoutRepository,
                                          SeatRepository seatRepository,
                                          ShowRepository showRepository,
                                          ShowSeatRepository showSeatRepository,
                                          PricingTierRepository pricingTierRepository,
                                          RefundPolicyRepository refundPolicyRepository,
                                          DiscountCodeRepository discountCodeRepository) {
        City city = new City();
        city.setName("Test City " + UUID.randomUUID());
        cityRepository.save(city);

        Theater theater = new Theater();
        theater.setCity(city);
        theater.setName("Test Theater");
        theaterRepository.save(theater);

        SeatLayout layout = new SeatLayout();
        layout.setTheater(theater);
        layout.setName("Main");
        layout.setTotalRows(3);
        layout.setSeatsPerRow(4);
        seatLayoutRepository.save(layout);

        List<Seat> seats = new ArrayList<>();
        IntStream.range(0, 3).forEach(rowIndex -> {
            char rowLabel = (char) ('A' + rowIndex);
            IntStream.rangeClosed(1, 4).forEach(seatNumber -> {
                Seat seat = new Seat();
                seat.setSeatLayout(layout);
                seat.setRowLabel(String.valueOf(rowLabel));
                seat.setSeatNumber(seatNumber);
                seat.setTier(seatNumber > 2 ? SeatTier.PREMIUM : SeatTier.REGULAR);
                seats.add(seat);
            });
        });
        seatRepository.saveAll(seats);

        PricingTier regular = new PricingTier();
        regular.setTheater(theater);
        regular.setTier(SeatTier.REGULAR);
        regular.setMarkupPercent(BigDecimal.ZERO);
        regular.setWeekendMultiplier(new BigDecimal("1.25"));
        pricingTierRepository.save(regular);

        PricingTier premium = new PricingTier();
        premium.setTheater(theater);
        premium.setTier(SeatTier.PREMIUM);
        premium.setMarkupPercent(new BigDecimal("20.00"));
        premium.setWeekendMultiplier(new BigDecimal("1.25"));
        pricingTierRepository.save(premium);

        Show show = new Show();
        show.setTheater(theater);
        show.setMovieTitle("Test Movie");
        show.setStartTime(LocalDateTime.now().plusDays(3));
        show.setBasePrice(new BigDecimal("100.00"));
        showRepository.save(show);

        List<ShowSeat> showSeats = seats.stream().map(seat -> {
            ShowSeat showSeat = new ShowSeat();
            showSeat.setShow(show);
            showSeat.setSeat(seat);
            showSeat.setStatus(ShowSeatStatus.AVAILABLE);
            return showSeat;
        }).toList();
        showSeatRepository.saveAll(showSeats);

        RefundPolicy policy = new RefundPolicy();
        policy.setName("Full");
        policy.setMinHoursBeforeShow(24);
        policy.setRefundPercent(new BigDecimal("100.00"));
        policy.setActive(true);
        refundPolicyRepository.save(policy);

        DiscountCode discountCode = new DiscountCode();
        discountCode.setCode("TEST10-" + UUID.randomUUID().toString().substring(0, 8));
        discountCode.setDiscountType(DiscountType.PERCENTAGE);
        discountCode.setValue(new BigDecimal("10.00"));
        discountCode.setValidFrom(LocalDateTime.now().minusDays(1));
        discountCode.setValidTo(LocalDateTime.now().plusDays(30));
        discountCode.setMaxUses(10);
        discountCode.setActive(true);
        discountCodeRepository.save(discountCode);

        return new TestCatalog(city, theater, show, showSeats.get(0), discountCode);
    }

    public record TestCatalog(City city, Theater theater, Show show, ShowSeat firstShowSeat, DiscountCode discountCode) {
    }
}
