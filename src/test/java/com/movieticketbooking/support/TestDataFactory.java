package com.movieticketbooking.support;

import com.movieticketbooking.converter.ModelConverter;
import com.movieticketbooking.domain.entity.StoredShow;
import com.movieticketbooking.domain.entity.StoredShowSeat;
import com.movieticketbooking.domain.enums.DiscountType;
import com.movieticketbooking.domain.enums.Role;
import com.movieticketbooking.domain.enums.SeatTier;
import com.movieticketbooking.domain.enums.ShowSeatStatus;
import com.movieticketbooking.domain.model.City;
import com.movieticketbooking.domain.model.DiscountCode;
import com.movieticketbooking.domain.model.PricingTier;
import com.movieticketbooking.domain.enums.RefundType;
import com.movieticketbooking.domain.model.ExpiryByTimeRefundPolicy;
import com.movieticketbooking.domain.model.Seat;
import com.movieticketbooking.domain.model.SeatLayout;
import com.movieticketbooking.domain.model.Show;
import com.movieticketbooking.domain.model.ShowSeat;
import com.movieticketbooking.domain.model.Theater;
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

    private static String newId() {
        return UUID.randomUUID().toString();
    }

    public static User createUser(UserRepository userRepository, PasswordEncoder passwordEncoder,
                                  ModelConverter modelConverter, String username, Role role) {
        User user = User.builder()
                .userID(newId())
                .username(username)
                .password(passwordEncoder.encode(username))
                .email(username + "@test.com")
                .role(role)
                .build();
        return modelConverter.toModel(userRepository.save(modelConverter.toStored(user)));
    }

    public static TestCatalog seedCatalog(CityRepository cityRepository,
                                          TheaterRepository theaterRepository,
                                          SeatLayoutRepository seatLayoutRepository,
                                          SeatRepository seatRepository,
                                          ShowRepository showRepository,
                                          ShowSeatRepository showSeatRepository,
                                          PricingTierRepository pricingTierRepository,
                                          RefundPolicyRepository refundPolicyRepository,
                                          DiscountCodeRepository discountCodeRepository,
                                          ModelConverter modelConverter) {
        City city = City.builder()
                .cityID(newId())
                .name("Test City " + UUID.randomUUID())
                .build();
        city = modelConverter.toModel(cityRepository.save(modelConverter.toStored(city)));

        Theater theater = Theater.builder()
                .theaterID(newId())
                .city(city)
                .name("Test Theater")
                .build();
        theater = Theater.builder()
                .theaterID(theaterRepository.save(modelConverter.toStored(theater)).getTheaterID())
                .city(city)
                .name(theater.getName())
                .build();

        SeatLayout layout = SeatLayout.builder()
                .seatLayoutID(newId())
                .theater(theater)
                .name("Main")
                .totalRows(3)
                .seatsPerRow(4)
                .build();
        String layoutID = seatLayoutRepository.save(modelConverter.toStored(layout)).getSeatLayoutID();
        layout = SeatLayout.builder()
                .seatLayoutID(layoutID)
                .theater(theater)
                .name(layout.getName())
                .totalRows(layout.getTotalRows())
                .seatsPerRow(layout.getSeatsPerRow())
                .build();

        List<Seat> seats = new ArrayList<>();
        SeatLayout finalLayout = layout;
        IntStream.range(0, 3).forEach(rowIndex -> {
            char rowLabel = (char) ('A' + rowIndex);
            IntStream.rangeClosed(1, 4).forEach(seatNumber -> seats.add(Seat.builder()
                    .seatID(newId())
                    .seatLayout(finalLayout)
                    .rowLabel(String.valueOf(rowLabel))
                    .seatNumber(seatNumber)
                    .tier(seatNumber > 2 ? SeatTier.PREMIUM : SeatTier.REGULAR)
                    .build()));
        });
        List<Seat> savedSeats = seatRepository.saveAll(seats.stream().map(modelConverter::toStored).toList()).stream()
                .map(modelConverter::toModel)
                .toList();

        PricingTier regularTier = PricingTier.builder()
                .pricingTierID(newId())
                .theater(theater)
                .tier(SeatTier.REGULAR)
                .markupPercent(BigDecimal.ZERO)
                .weekendMultiplier(new BigDecimal("1.25"))
                .build();
        pricingTierRepository.save(modelConverter.toStored(regularTier));

        PricingTier premiumTier = PricingTier.builder()
                .pricingTierID(newId())
                .theater(theater)
                .tier(SeatTier.PREMIUM)
                .markupPercent(new BigDecimal("20.00"))
                .weekendMultiplier(new BigDecimal("1.25"))
                .build();
        pricingTierRepository.save(modelConverter.toStored(premiumTier));

        Show show = Show.builder()
                .showID(newId())
                .theater(theater)
                .movieTitle("Test Movie")
                .startTime(LocalDateTime.now().plusDays(3))
                .basePrice(new BigDecimal("100.00"))
                .build();
        String showID = showRepository.save(modelConverter.toStored(show)).getShowID();
        Show savedShow = Show.builder()
                .showID(showID)
                .theater(theater)
                .movieTitle(show.getMovieTitle())
                .startTime(show.getStartTime())
                .basePrice(show.getBasePrice())
                .build();

        StoredShow managedShow = showRepository.getReferenceById(showID);
        List<StoredShowSeat> storedShowSeats = savedSeats.stream()
                .map(seat -> StoredShowSeat.builder()
                        .showSeatID(newId())
                        .show(managedShow)
                        .seat(seatRepository.getReferenceById(seat.getSeatID()))
                        .status(ShowSeatStatus.AVAILABLE)
                        .build())
                .toList();
        showSeatRepository.saveAll(storedShowSeats);
        ShowSeat firstShowSeat = modelConverter.toModelWithSeat(
                showSeatRepository.findByShowIdWithSeat(savedShow.getShowID()).get(0));
        firstShowSeat.setShow(savedShow);

        ExpiryByTimeRefundPolicy refundPolicy = ExpiryByTimeRefundPolicy.builder()
                .refundPolicyID(newId())
                .name("Full")
                .minHoursBeforeShow(24)
                .refundPercentage(new BigDecimal("100.00"))
                .refundType(RefundType.EXPIRY_BY_TIME)
                .active(true)
                .build();
        refundPolicyRepository.save(modelConverter.toStored(refundPolicy));

        DiscountCode discountCode = DiscountCode.builder()
                .discountCodeID(newId())
                .code("TEST10-" + UUID.randomUUID().toString().substring(0, 8))
                .discountType(DiscountType.PERCENTAGE)
                .value(new BigDecimal("10.00"))
                .validFrom(LocalDateTime.now().minusDays(1))
                .validTo(LocalDateTime.now().plusDays(30))
                .maxUses(10)
                .active(true)
                .build();
        discountCode = modelConverter.toModel(discountCodeRepository.save(modelConverter.toStored(discountCode)));

        return new TestCatalog(city, theater, savedShow, firstShowSeat, discountCode);
    }

    public record TestCatalog(City city, Theater theater, Show show, ShowSeat firstShowSeat, DiscountCode discountCode) {
    }
}
