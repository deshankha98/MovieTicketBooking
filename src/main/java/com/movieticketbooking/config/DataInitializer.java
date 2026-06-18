package com.movieticketbooking.config;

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
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

@Slf4j
@Configuration
@Profile("!test")
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(UserRepository userRepository,
                               CityRepository cityRepository,
                               TheaterRepository theaterRepository,
                               SeatLayoutRepository seatLayoutRepository,
                               SeatRepository seatRepository,
                               ShowRepository showRepository,
                               ShowSeatRepository showSeatRepository,
                               PricingTierRepository pricingTierRepository,
                               RefundPolicyRepository refundPolicyRepository,
                               DiscountCodeRepository discountCodeRepository,
                               PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() > 0) {
                return;
            }

            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin"));
            admin.setEmail("admin@moviebooking.com");
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);

            User customer = new User();
            customer.setUsername("customer");
            customer.setPassword(passwordEncoder.encode("customer"));
            customer.setEmail("customer@moviebooking.com");
            customer.setRole(Role.CUSTOMER);
            userRepository.save(customer);

            City mumbai = new City();
            mumbai.setName("Mumbai");
            cityRepository.save(mumbai);

            Theater pvr = new Theater();
            pvr.setCity(mumbai);
            pvr.setName("PVR Andheri");
            theaterRepository.save(pvr);

            Theater inox = new Theater();
            inox.setCity(mumbai);
            inox.setName("INOX Malad");
            theaterRepository.save(inox);

            seedSeatLayout(pvr, seatLayoutRepository, seatRepository);
            seedSeatLayout(inox, seatLayoutRepository, seatRepository);

            seedPricingTiers(pvr, pricingTierRepository);
            seedPricingTiers(inox, pricingTierRepository);

            Show weekendShow = createShow(showRepository, pvr, "Dune: Part Three",
                    LocalDateTime.now().plusDays(2).withHour(18).withMinute(0).withSecond(0).withNano(0),
                    new BigDecimal("250.00"));
            Show weekdayShow = createShow(showRepository, inox, "Oppenheimer",
                    LocalDateTime.now().plusDays(1).withHour(20).withMinute(0).withSecond(0).withNano(0),
                    new BigDecimal("200.00"));

            seedShowSeats(weekendShow, pvr.getId(), seatLayoutRepository, seatRepository, showSeatRepository);
            seedShowSeats(weekdayShow, inox.getId(), seatLayoutRepository, seatRepository, showSeatRepository);

            RefundPolicy fullRefund = new RefundPolicy();
            fullRefund.setName("Full refund 48h+");
            fullRefund.setMinHoursBeforeShow(48);
            fullRefund.setRefundPercent(new BigDecimal("100.00"));
            fullRefund.setActive(true);
            refundPolicyRepository.save(fullRefund);

            RefundPolicy partialRefund = new RefundPolicy();
            partialRefund.setName("Partial refund 24h+");
            partialRefund.setMinHoursBeforeShow(24);
            partialRefund.setRefundPercent(new BigDecimal("50.00"));
            partialRefund.setActive(true);
            refundPolicyRepository.save(partialRefund);

            DiscountCode save10 = new DiscountCode();
            save10.setCode("SAVE10");
            save10.setDiscountType(DiscountType.PERCENTAGE);
            save10.setValue(new BigDecimal("10.00"));
            save10.setValidFrom(LocalDateTime.now().minusDays(1));
            save10.setValidTo(LocalDateTime.now().plusMonths(1));
            save10.setMaxUses(100);
            save10.setActive(true);
            discountCodeRepository.save(save10);

            log.info("Seed data initialized successfully");
        };
    }

    private static void seedSeatLayout(Theater theater,
                                       SeatLayoutRepository seatLayoutRepository,
                                       SeatRepository seatRepository) {
        SeatLayout layout = new SeatLayout();
        layout.setTheater(theater);
        layout.setName("Standard");
        layout.setTotalRows(5);
        layout.setSeatsPerRow(8);
        seatLayoutRepository.save(layout);

        List<Seat> seats = new ArrayList<>();
        IntStream.range(0, 5).forEach(rowIndex -> {
            char rowLabel = (char) ('A' + rowIndex);
            IntStream.rangeClosed(1, 8).forEach(seatNumber -> {
                Seat seat = new Seat();
                seat.setSeatLayout(layout);
                seat.setRowLabel(String.valueOf(rowLabel));
                seat.setSeatNumber(seatNumber);
                seat.setTier(seatNumber > 6 ? SeatTier.PREMIUM : SeatTier.REGULAR);
                seats.add(seat);
            });
        });
        seatRepository.saveAll(seats);
    }

    private static void seedPricingTiers(Theater theater, PricingTierRepository pricingTierRepository) {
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
    }

    private static Show createShow(ShowRepository showRepository, Theater theater, String title,
                                   LocalDateTime startTime, BigDecimal basePrice) {
        Show show = new Show();
        show.setTheater(theater);
        show.setMovieTitle(title);
        show.setStartTime(startTime);
        show.setBasePrice(basePrice);
        return showRepository.save(show);
    }

    private static void seedShowSeats(Show show, Long theaterId,
                                      SeatLayoutRepository seatLayoutRepository,
                                      SeatRepository seatRepository,
                                      ShowSeatRepository showSeatRepository) {
        SeatLayout layout = seatLayoutRepository.findByTheaterId(theaterId).get(0);
        List<Seat> seats = seatRepository.findBySeatLayoutId(layout.getId());
        List<ShowSeat> showSeats = seats.stream().map(seat -> {
            ShowSeat showSeat = new ShowSeat();
            showSeat.setShow(show);
            showSeat.setSeat(seat);
            showSeat.setStatus(ShowSeatStatus.AVAILABLE);
            return showSeat;
        }).toList();
        showSeatRepository.saveAll(showSeats);
    }
}
