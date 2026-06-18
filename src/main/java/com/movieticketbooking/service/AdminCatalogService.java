package com.movieticketbooking.service;

import com.movieticketbooking.converter.ModelConverter;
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
import com.movieticketbooking.exception.ErrorCode;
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
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

@Service
@Slf4j
public class AdminCatalogService {

    private final CityRepository cityRepository;
    private final TheaterRepository theaterRepository;
    private final ShowRepository showRepository;
    private final SeatLayoutRepository seatLayoutRepository;
    private final SeatRepository seatRepository;
    private final ShowSeatRepository showSeatRepository;
    private final PricingTierRepository pricingTierRepository;
    private final RefundPolicyRepository refundPolicyRepository;
    private final DiscountCodeRepository discountCodeRepository;
    private final ModelConverter modelConverter;
    private final IDGeneratorService idGeneratorService;

    public AdminCatalogService(CityRepository cityRepository,
                               TheaterRepository theaterRepository,
                               ShowRepository showRepository,
                               SeatLayoutRepository seatLayoutRepository,
                               SeatRepository seatRepository,
                               ShowSeatRepository showSeatRepository,
                               PricingTierRepository pricingTierRepository,
                               RefundPolicyRepository refundPolicyRepository,
                               DiscountCodeRepository discountCodeRepository,
                               ModelConverter modelConverter,
                               IDGeneratorService idGeneratorService) {
        this.cityRepository = cityRepository;
        this.theaterRepository = theaterRepository;
        this.showRepository = showRepository;
        this.seatLayoutRepository = seatLayoutRepository;
        this.seatRepository = seatRepository;
        this.showSeatRepository = showSeatRepository;
        this.pricingTierRepository = pricingTierRepository;
        this.refundPolicyRepository = refundPolicyRepository;
        this.discountCodeRepository = discountCodeRepository;
        this.modelConverter = modelConverter;
        this.idGeneratorService = idGeneratorService;
    }

    @Transactional
    public City createCity(String name) {
        City city = City.builder().name(name).build();
        if (city.getCityID() == null || city.getCityID().isBlank()) {
            city.setCityID(idGeneratorService.createID());
        }
        return modelConverter.toModel(cityRepository.save(modelConverter.toStored(city)));
    }

    @Transactional(readOnly = true)
    public List<City> getAllCities() {
        return modelConverter.toCityModels(cityRepository.findAll());
    }

    @Transactional
    public Theater createTheater(String cityID, String name) {
        City city = cityRepository.findById(cityID)
                .map(modelConverter::toModel)
                .orElseThrow(() -> new MovieTicketManagementException(
                        ErrorCode.NOT_FOUND, "City not found: " + cityID));

        Theater theater = Theater.builder().city(city).name(name).build();
        if (theater.getTheaterID() == null || theater.getTheaterID().isBlank()) {
            theater.setTheaterID(idGeneratorService.createID());
        }
        return modelConverter.toModelWithCity(theaterRepository.save(modelConverter.toStored(theater)));
    }

    @Transactional(readOnly = true)
    public List<Theater> getTheatersByCity(String cityID) {
        return modelConverter.toTheaterModels(theaterRepository.findByCity_CityID(cityID));
    }

    @Transactional
    public Show createShow(String theaterID, String movieTitle, LocalDateTime startTime, java.math.BigDecimal basePrice) {
        Theater theater = theaterRepository.findById(theaterID)
                .map(modelConverter::toModelWithCity)
                .orElseThrow(() -> new MovieTicketManagementException(
                        ErrorCode.NOT_FOUND, "Theater not found: " + theaterID));

        Show show = Show.builder()
                .theater(theater)
                .movieTitle(movieTitle)
                .startTime(startTime)
                .basePrice(basePrice)
                .build();
        if (show.getShowID() == null || show.getShowID().isBlank()) {
            show.setShowID(idGeneratorService.createID());
        }

        Show savedShow = modelConverter.toModelWithTheaterAndCity(showRepository.save(modelConverter.toStored(show)));
        initializeShowSeats(savedShow, theater.getTheaterID());
        return savedShow;
    }

    @Transactional
    public SeatLayout createSeatLayout(String theaterID, String name, int totalRows, int seatsPerRow) {
        Theater theater = theaterRepository.findById(theaterID)
                .map(modelConverter::toModelWithCity)
                .orElseThrow(() -> new MovieTicketManagementException(
                        ErrorCode.NOT_FOUND, "Theater not found: " + theaterID));

        if (totalRows <= 0 || seatsPerRow <= 0) {
            throw new MovieTicketManagementException(
                    ErrorCode.BOOKING_VALIDATION_ERROR, "Seat layout dimensions must be positive.");
        }

        SeatLayout layout = SeatLayout.builder()
                .theater(theater)
                .name(name)
                .totalRows(totalRows)
                .seatsPerRow(seatsPerRow)
                .build();
        if (layout.getSeatLayoutID() == null || layout.getSeatLayoutID().isBlank()) {
            layout.setSeatLayoutID(idGeneratorService.createID());
        }
        SeatLayout savedLayout = modelConverter.toModel(seatLayoutRepository.save(modelConverter.toStored(layout)));

        List<Seat> seats = new ArrayList<>();
        IntStream.range(0, totalRows).forEach(rowIndex -> {
            char rowLabel = (char) ('A' + rowIndex);
            IntStream.rangeClosed(1, seatsPerRow).forEach(seatNumber -> seats.add(Seat.builder()
                    .seatLayout(savedLayout)
                    .rowLabel(String.valueOf(rowLabel))
                    .seatNumber(seatNumber)
                    .tier(seatNumber > seatsPerRow - 2 ? SeatTier.PREMIUM : SeatTier.REGULAR)
                    .build()));
        });
        seats.forEach(seat -> {
            if (seat.getSeatID() == null || seat.getSeatID().isBlank()) {
                seat.setSeatID(idGeneratorService.createID());
            }
        });
        seatRepository.saveAll(seats.stream().map(modelConverter::toStored).toList());
        return savedLayout;
    }

    @Transactional(readOnly = true)
    public List<Seat> showSeats(String theaterID) {
        theaterRepository.findById(theaterID)
                .orElseThrow(() -> new MovieTicketManagementException(
                        ErrorCode.NOT_FOUND, "Theater not found: " + theaterID));

        SeatLayout layout = seatLayoutRepository.findByTheater_TheaterID(theaterID)
                .map(modelConverter::toModel)
                .orElseThrow(() -> new MovieTicketManagementException(
                        ErrorCode.SEAT_LAYOUT_NOT_FOUND, "No seat layout found for theater: " + theaterID));

        return seatRepository.findBySeatLayout_SeatLayoutID(layout.getSeatLayoutID()).stream()
                .map(modelConverter::toModel)
                .toList();
    }

    @Transactional
    public Seat updateSeat(String theaterID, String seatID, String seatLayoutID, String rowLabel,
                           int seatNumber, SeatTier tier) {
        theaterRepository.findById(theaterID)
                .orElseThrow(() -> new MovieTicketManagementException(
                        ErrorCode.NOT_FOUND, "Theater not found: " + theaterID));

        SeatLayout layout = seatLayoutRepository.findByTheater_TheaterID(theaterID)
                .map(modelConverter::toModel)
                .orElseThrow(() -> new MovieTicketManagementException(
                        ErrorCode.SEAT_LAYOUT_NOT_FOUND, "No seat layout found for theater: " + theaterID));

        if (!layout.getSeatLayoutID().equals(seatLayoutID)) {
            throw new MovieTicketManagementException(
                    ErrorCode.BOOKING_VALIDATION_ERROR, "Seat layout does not belong to theater: " + theaterID);
        }

        Seat seat = seatRepository.findById(seatID)
                .map(modelConverter::toModel)
                .orElseThrow(() -> new MovieTicketManagementException(
                        ErrorCode.NOT_FOUND, "Seat not found: " + seatID));

        if (seat.getSeatLayout() == null || !layout.getSeatLayoutID().equals(seat.getSeatLayout().getSeatLayoutID())) {
            throw new MovieTicketManagementException(
                    ErrorCode.BOOKING_VALIDATION_ERROR, "Seat does not belong to theater: " + theaterID);
        }

        if (seatRepository.existsBySeatLayout_SeatLayoutIDAndRowLabelAndSeatNumberAndSeatIDNot(
                layout.getSeatLayoutID(), rowLabel, seatNumber, seatID)) {
            throw new MovieTicketManagementException(
                    ErrorCode.BOOKING_VALIDATION_ERROR,
                    "Seat already exists at row " + rowLabel + " number " + seatNumber);
        }

        seat.setRowLabel(rowLabel);
        seat.setSeatNumber(seatNumber);
        seat.setTier(tier);
        seat.setSeatLayout(layout);

        return modelConverter.toModel(seatRepository.save(modelConverter.toStored(seat)));
    }

    @Transactional
    public PricingTier createPricingTier(String theaterID, SeatTier tier, java.math.BigDecimal markupPercent,
                                         java.math.BigDecimal weekendMultiplier) {
        Theater theater = theaterRepository.findById(theaterID)
                .map(modelConverter::toModelWithCity)
                .orElseThrow(() -> new MovieTicketManagementException(
                        ErrorCode.NOT_FOUND, "Theater not found: " + theaterID));

        PricingTier pricingTier = PricingTier.builder()
                .theater(theater)
                .tier(tier)
                .markupPercent(markupPercent)
                .weekendMultiplier(weekendMultiplier)
                .build();
        if (pricingTier.getPricingTierID() == null || pricingTier.getPricingTierID().isBlank()) {
            pricingTier.setPricingTierID(idGeneratorService.createID());
        }
        return modelConverter.toModel(pricingTierRepository.save(modelConverter.toStored(pricingTier)));
    }

    @Transactional
    public ExpiryByTimeRefundPolicy createRefundPolicy(String name, int minHoursBeforeShow,
                                                       java.math.BigDecimal refundPercentage) {
        ExpiryByTimeRefundPolicy policy = ExpiryByTimeRefundPolicy.builder()
                .name(name)
                .minHoursBeforeShow(minHoursBeforeShow)
                .refundPercentage(refundPercentage)
                .refundType(RefundType.EXPIRY_BY_TIME)
                .active(true)
                .build();
        if (policy.getRefundPolicyID() == null || policy.getRefundPolicyID().isBlank()) {
            policy.setRefundPolicyID(idGeneratorService.createID());
        }
        return (ExpiryByTimeRefundPolicy) modelConverter.toModel(
                refundPolicyRepository.save(modelConverter.toStored(policy)));
    }

    @Transactional
    public DiscountCode createDiscountCode(DiscountCode discountCode) {
        if (discountCode.getDiscountCodeID() == null || discountCode.getDiscountCodeID().isBlank()) {
            discountCode.setDiscountCodeID(idGeneratorService.createID());
        }
        return modelConverter.toModel(discountCodeRepository.save(modelConverter.toStored(discountCode)));
    }

    @Transactional(readOnly = true)
    public List<Show> browseShows(String cityID, LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        return modelConverter.toShowModels(showRepository.findByCityAndDate(cityID, startOfDay, endOfDay));
    }

    private void initializeShowSeats(Show show, String theaterID) {
        SeatLayout layout = seatLayoutRepository.findByTheater_TheaterID(theaterID).map(modelConverter::toModel).orElseThrow(() -> {
            String errorMsg = "No seat layout found for theaterId: {}" + theaterID;
            log.error(errorMsg);
            return new MovieTicketManagementException(ErrorCode.SEAT_LAYOUT_NOT_FOUND, errorMsg);
        });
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

        showSeats.forEach(showSeat -> {
            if (showSeat.getShowSeatID() == null || showSeat.getShowSeatID().isBlank()) {
                showSeat.setShowSeatID(idGeneratorService.createID());
            }
        });
        showSeatRepository.saveAll(showSeats.stream().map(modelConverter::toStored).toList());
    }
}
