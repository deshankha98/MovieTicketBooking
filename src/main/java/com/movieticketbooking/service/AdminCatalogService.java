package com.movieticketbooking.service;

import com.movieticketbooking.domain.entity.City;
import com.movieticketbooking.domain.entity.DiscountCode;
import com.movieticketbooking.domain.entity.PricingTier;
import com.movieticketbooking.domain.entity.RefundPolicy;
import com.movieticketbooking.domain.entity.Seat;
import com.movieticketbooking.domain.entity.SeatLayout;
import com.movieticketbooking.domain.entity.Show;
import com.movieticketbooking.domain.entity.ShowSeat;
import com.movieticketbooking.domain.entity.Theater;
import com.movieticketbooking.domain.enums.SeatTier;
import com.movieticketbooking.domain.enums.ShowSeatStatus;
import com.movieticketbooking.exception.BookingValidationException;
import com.movieticketbooking.exception.ResourceNotFoundException;
import com.movieticketbooking.repository.CityRepository;
import com.movieticketbooking.repository.DiscountCodeRepository;
import com.movieticketbooking.repository.PricingTierRepository;
import com.movieticketbooking.repository.RefundPolicyRepository;
import com.movieticketbooking.repository.SeatLayoutRepository;
import com.movieticketbooking.repository.SeatRepository;
import com.movieticketbooking.repository.ShowRepository;
import com.movieticketbooking.repository.ShowSeatRepository;
import com.movieticketbooking.repository.TheaterRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

@Service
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

    public AdminCatalogService(CityRepository cityRepository,
                               TheaterRepository theaterRepository,
                               ShowRepository showRepository,
                               SeatLayoutRepository seatLayoutRepository,
                               SeatRepository seatRepository,
                               ShowSeatRepository showSeatRepository,
                               PricingTierRepository pricingTierRepository,
                               RefundPolicyRepository refundPolicyRepository,
                               DiscountCodeRepository discountCodeRepository) {
        this.cityRepository = cityRepository;
        this.theaterRepository = theaterRepository;
        this.showRepository = showRepository;
        this.seatLayoutRepository = seatLayoutRepository;
        this.seatRepository = seatRepository;
        this.showSeatRepository = showSeatRepository;
        this.pricingTierRepository = pricingTierRepository;
        this.refundPolicyRepository = refundPolicyRepository;
        this.discountCodeRepository = discountCodeRepository;
    }

    @Transactional
    public City createCity(String name) {
        City city = new City();
        city.setName(name);
        return cityRepository.save(city);
    }

    @Transactional(readOnly = true)
    public List<City> getAllCities() {
        return cityRepository.findAll();
    }

    @Transactional
    public Theater createTheater(Long cityId, String name) {
        City city = cityRepository.findById(cityId)
                .orElseThrow(() -> new ResourceNotFoundException("City not found: " + cityId));

        Theater theater = new Theater();
        theater.setCity(city);
        theater.setName(name);
        return theaterRepository.save(theater);
    }

    @Transactional(readOnly = true)
    public List<Theater> getTheatersByCity(Long cityId) {
        return theaterRepository.findByCityId(cityId);
    }

    @Transactional
    public Show createShow(Long theaterId, String movieTitle, LocalDateTime startTime, java.math.BigDecimal basePrice) {
        Theater theater = theaterRepository.findById(theaterId)
                .orElseThrow(() -> new ResourceNotFoundException("Theater not found: " + theaterId));

        Show show = new Show();
        show.setTheater(theater);
        show.setMovieTitle(movieTitle);
        show.setStartTime(startTime);
        show.setBasePrice(basePrice);
        Show savedShow = showRepository.save(show);

        initializeShowSeats(savedShow, theater.getId());
        return savedShow;
    }

    @Transactional
    public SeatLayout createSeatLayout(Long theaterId, String name, int totalRows, int seatsPerRow) {
        Theater theater = theaterRepository.findById(theaterId)
                .orElseThrow(() -> new ResourceNotFoundException("Theater not found: " + theaterId));

        if (totalRows <= 0 || seatsPerRow <= 0) {
            throw new BookingValidationException("Seat layout dimensions must be positive.");
        }

        SeatLayout layout = new SeatLayout();
        layout.setTheater(theater);
        layout.setName(name);
        layout.setTotalRows(totalRows);
        layout.setSeatsPerRow(seatsPerRow);
        SeatLayout savedLayout = seatLayoutRepository.save(layout);

        List<Seat> seats = new ArrayList<>();
        IntStream.range(0, totalRows).forEach(rowIndex -> {
            char rowLabel = (char) ('A' + rowIndex);
            IntStream.rangeClosed(1, seatsPerRow).forEach(seatNumber -> {
                Seat seat = new Seat();
                seat.setSeatLayout(savedLayout);
                seat.setRowLabel(String.valueOf(rowLabel));
                seat.setSeatNumber(seatNumber);
                seat.setTier(seatNumber > seatsPerRow - 2 ? SeatTier.PREMIUM : SeatTier.REGULAR);
                seats.add(seat);
            });
        });
        seatRepository.saveAll(seats);
        return savedLayout;
    }

    @Transactional
    public PricingTier createPricingTier(Long theaterId, SeatTier tier, java.math.BigDecimal markupPercent, java.math.BigDecimal weekendMultiplier) {
        Theater theater = theaterRepository.findById(theaterId)
                .orElseThrow(() -> new ResourceNotFoundException("Theater not found: " + theaterId));

        PricingTier pricingTier = new PricingTier();
        pricingTier.setTheater(theater);
        pricingTier.setTier(tier);
        pricingTier.setMarkupPercent(markupPercent);
        pricingTier.setWeekendMultiplier(weekendMultiplier);
        return pricingTierRepository.save(pricingTier);
    }

    @Transactional
    public RefundPolicy createRefundPolicy(String name, int minHoursBeforeShow, java.math.BigDecimal refundPercent) {
        RefundPolicy policy = new RefundPolicy();
        policy.setName(name);
        policy.setMinHoursBeforeShow(minHoursBeforeShow);
        policy.setRefundPercent(refundPercent);
        policy.setActive(true);
        return refundPolicyRepository.save(policy);
    }

    @Transactional
    public DiscountCode createDiscountCode(DiscountCode discountCode) {
        return discountCodeRepository.save(discountCode);
    }

    @Transactional(readOnly = true)
    public List<Show> browseShows(Long cityId, LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        return showRepository.findByCityAndDate(cityId, startOfDay, endOfDay);
    }

    private void initializeShowSeats(Show show, Long theaterId) {
        List<SeatLayout> layouts = seatLayoutRepository.findByTheaterId(theaterId);
        if (layouts.isEmpty()) {
            throw new BookingValidationException("Theater has no seat layout configured.");
        }

        SeatLayout layout = layouts.get(0);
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
