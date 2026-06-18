package com.movieticketbooking.config;

import com.movieticketbooking.converter.ModelConverter;
import com.movieticketbooking.domain.enums.DiscountType;
import com.movieticketbooking.domain.enums.RefundType;
import com.movieticketbooking.domain.enums.Role;
import com.movieticketbooking.domain.enums.SeatTier;
import com.movieticketbooking.domain.enums.ShowSeatStatus;
import com.movieticketbooking.domain.model.City;
import com.movieticketbooking.domain.model.DiscountCode;
import com.movieticketbooking.domain.model.ExpiryByTimeRefundPolicy;
import com.movieticketbooking.domain.model.PricingTier;
import com.movieticketbooking.domain.model.Seat;
import com.movieticketbooking.domain.model.SeatLayout;
import com.movieticketbooking.domain.model.Show;
import com.movieticketbooking.domain.model.ShowSeat;
import com.movieticketbooking.domain.model.Theater;
import com.movieticketbooking.domain.model.User;
import com.movieticketbooking.exception.MovieTicketManagementException;
import com.movieticketbooking.exception.ErrorCode;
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
import com.movieticketbooking.service.IDGeneratorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

@Slf4j
@Component
@Profile("!test")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CityRepository cityRepository;
    private final TheaterRepository theaterRepository;
    private final SeatLayoutRepository seatLayoutRepository;
    private final SeatRepository seatRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final PricingTierRepository pricingTierRepository;
    private final RefundPolicyRepository refundPolicyRepository;
    private final DiscountCodeRepository discountCodeRepository;
    private final PasswordEncoder passwordEncoder;
    private final ModelConverter modelConverter;
    private final IDGeneratorService idGeneratorService;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        User admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin"))
                .email("admin@moviebooking.com")
                .role(Role.ADMIN)
                .build();
        admin.setUserID(idGeneratorService.createID());
        userRepository.save(modelConverter.toStored(admin));

        User customer = User.builder()
                .username("customer")
                .password(passwordEncoder.encode("customer"))
                .email("customer@moviebooking.com")
                .role(Role.CUSTOMER)
                .build();
        customer.setUserID(idGeneratorService.createID());
        userRepository.save(modelConverter.toStored(customer));

        City mumbai = City.builder().name("Mumbai").build();
        mumbai.setCityID(idGeneratorService.createID());
        mumbai = modelConverter.toModel(cityRepository.save(modelConverter.toStored(mumbai)));

        Theater pvr = Theater.builder().city(mumbai).name("PVR Andheri").build();
        pvr.setTheaterID(idGeneratorService.createID());
        pvr = modelConverter.toModelWithCity(theaterRepository.save(modelConverter.toStored(pvr)));

        Theater inox = Theater.builder().city(mumbai).name("INOX Malad").build();
        inox.setTheaterID(idGeneratorService.createID());
        inox = modelConverter.toModelWithCity(theaterRepository.save(modelConverter.toStored(inox)));

        seedSeatLayout(pvr);
        seedSeatLayout(inox);

        seedPricingTiers(pvr);
        seedPricingTiers(inox);

        Show weekendShow = createShow(pvr, "Dune: Part Three",
                LocalDateTime.now().plusDays(2).withHour(18).withMinute(0).withSecond(0).withNano(0),
                new BigDecimal("250.00"));
        Show weekdayShow = createShow(inox, "Oppenheimer",
                LocalDateTime.now().plusDays(1).withHour(20).withMinute(0).withSecond(0).withNano(0),
                new BigDecimal("200.00"));

        seedShowSeats(weekendShow, pvr.getTheaterID());
        seedShowSeats(weekdayShow, inox.getTheaterID());

        ExpiryByTimeRefundPolicy fullRefund = ExpiryByTimeRefundPolicy.builder()
                .name("Full refund 48h+")
                .minHoursBeforeShow(48)
                .refundPercentage(new BigDecimal("100.00"))
                .refundType(RefundType.EXPIRY_BY_TIME)
                .active(true)
                .build();
        fullRefund.setRefundPolicyID(idGeneratorService.createID());
        refundPolicyRepository.save(modelConverter.toStored(fullRefund));

        ExpiryByTimeRefundPolicy partialRefund = ExpiryByTimeRefundPolicy.builder()
                .name("Partial refund 24h+")
                .minHoursBeforeShow(24)
                .refundPercentage(new BigDecimal("50.00"))
                .refundType(RefundType.EXPIRY_BY_TIME)
                .active(true)
                .build();
        partialRefund.setRefundPolicyID(idGeneratorService.createID());
        refundPolicyRepository.save(modelConverter.toStored(partialRefund));

        DiscountCode save10 = DiscountCode.builder()
                .code("SAVE10")
                .discountType(DiscountType.PERCENTAGE)
                .value(new BigDecimal("10.00"))
                .validFrom(LocalDateTime.now().minusDays(1))
                .validTo(LocalDateTime.now().plusMonths(1))
                .maxUses(100)
                .active(true)
                .build();
        save10.setDiscountCodeID(idGeneratorService.createID());
        discountCodeRepository.save(modelConverter.toStored(save10));

        log.info("Seed data initialized successfully");
    }

    private void seedSeatLayout(Theater theater) {
        SeatLayout layout = SeatLayout.builder()
                .theater(theater)
                .name("Standard")
                .totalRows(5)
                .seatsPerRow(8)
                .build();
        layout.setSeatLayoutID(idGeneratorService.createID());
        layout = modelConverter.toModel(seatLayoutRepository.save(modelConverter.toStored(layout)));

        List<Seat> seats = new ArrayList<>();
        SeatLayout finalLayout = layout;
        IntStream.range(0, 5).forEach(rowIndex -> {
            char rowLabel = (char) ('A' + rowIndex);
            IntStream.rangeClosed(1, 8).forEach(seatNumber -> seats.add(Seat.builder()
                    .seatLayout(finalLayout)
                    .rowLabel(String.valueOf(rowLabel))
                    .seatNumber(seatNumber)
                    .tier(seatNumber > 6 ? SeatTier.PREMIUM : SeatTier.REGULAR)
                    .build()));
        });
        seats.forEach(seat -> seat.setSeatID(idGeneratorService.createID()));
        seatRepository.saveAll(seats.stream().map(modelConverter::toStored).toList());
    }

    private void seedPricingTiers(Theater theater) {
        PricingTier regular = PricingTier.builder()
                .theater(theater)
                .tier(SeatTier.REGULAR)
                .markupPercent(BigDecimal.ZERO)
                .weekendMultiplier(new BigDecimal("1.25"))
                .build();
        regular.setPricingTierID(idGeneratorService.createID());
        pricingTierRepository.save(modelConverter.toStored(regular));

        PricingTier premium = PricingTier.builder()
                .theater(theater)
                .tier(SeatTier.PREMIUM)
                .markupPercent(new BigDecimal("20.00"))
                .weekendMultiplier(new BigDecimal("1.25"))
                .build();
        premium.setPricingTierID(idGeneratorService.createID());
        pricingTierRepository.save(modelConverter.toStored(premium));
    }

    private Show createShow(Theater theater, String title, LocalDateTime startTime, BigDecimal basePrice) {
        Show show = Show.builder()
                .theater(theater)
                .movieTitle(title)
                .startTime(startTime)
                .basePrice(basePrice)
                .build();
        show.setShowID(idGeneratorService.createID());
        return modelConverter.toModelWithTheaterAndCity(showRepository.save(modelConverter.toStored(show)));
    }

    private void seedShowSeats(Show show, String theaterID) {
        SeatLayout layout = modelConverter.toModel(seatLayoutRepository.findByTheater_TheaterID(theaterID).orElseThrow(() -> {
            String errorMsg = "No seat layout found for theaterId: " + theaterID;
            log.error(errorMsg);
            return new MovieTicketManagementException(ErrorCode.SEAT_LAYOUT_NOT_FOUND, errorMsg);
        }));
        List<Seat> seats = seatRepository.findBySeatLayout_SeatLayoutID(layout.getSeatLayoutID()).stream()
                .map(modelConverter::toModel)
                .toList();

        List<ShowSeat> showSeats = seats.stream()
                .map(seat -> ShowSeat.builder()
                        .show(show)
                        .seat(seat)
                        .status(ShowSeatStatus.AVAILABLE)
                        .build())
                .toList();
        showSeats.forEach(showSeat -> showSeat.setShowSeatID(idGeneratorService.createID()));
        showSeatRepository.saveAll(showSeats.stream().map(modelConverter::toStored).toList());
    }
}
