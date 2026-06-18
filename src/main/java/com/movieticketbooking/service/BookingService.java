package com.movieticketbooking.service;

import com.movieticketbooking.config.BookingProperties;
import com.movieticketbooking.domain.entity.Booking;
import com.movieticketbooking.domain.entity.BookingSeat;
import com.movieticketbooking.domain.entity.DiscountCode;
import com.movieticketbooking.domain.entity.Payment;
import com.movieticketbooking.domain.entity.Seat;
import com.movieticketbooking.domain.entity.Show;
import com.movieticketbooking.domain.entity.ShowSeat;
import com.movieticketbooking.domain.entity.User;
import com.movieticketbooking.domain.enums.BookingStatus;
import com.movieticketbooking.domain.enums.PaymentStatus;
import com.movieticketbooking.domain.enums.ShowSeatStatus;
import com.movieticketbooking.event.BookingConfirmedEvent;
import com.movieticketbooking.exception.BookingValidationException;
import com.movieticketbooking.exception.HoldExpiredException;
import com.movieticketbooking.exception.ResourceNotFoundException;
import com.movieticketbooking.exception.SeatUnavailableException;
import com.movieticketbooking.repository.BookingRepository;
import com.movieticketbooking.repository.BookingSeatRepository;
import com.movieticketbooking.repository.DiscountCodeRepository;
import com.movieticketbooking.repository.PaymentRepository;
import com.movieticketbooking.repository.ShowRepository;
import com.movieticketbooking.repository.ShowSeatRepository;
import com.movieticketbooking.service.pricing.PricingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
public class BookingService {

    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final PaymentRepository paymentRepository;
    private final DiscountCodeRepository discountCodeRepository;
    private final PricingService pricingService;
    private final RefundService refundService;
    private final CurrentUserService currentUserService;
    private final BookingProperties bookingProperties;
    private final ApplicationEventPublisher eventPublisher;

    public BookingService(ShowRepository showRepository,
                          ShowSeatRepository showSeatRepository,
                          BookingRepository bookingRepository,
                          BookingSeatRepository bookingSeatRepository,
                          PaymentRepository paymentRepository,
                          DiscountCodeRepository discountCodeRepository,
                          PricingService pricingService,
                          RefundService refundService,
                          CurrentUserService currentUserService,
                          BookingProperties bookingProperties,
                          ApplicationEventPublisher eventPublisher) {
        this.showRepository = showRepository;
        this.showSeatRepository = showSeatRepository;
        this.bookingRepository = bookingRepository;
        this.bookingSeatRepository = bookingSeatRepository;
        this.paymentRepository = paymentRepository;
        this.discountCodeRepository = discountCodeRepository;
        this.pricingService = pricingService;
        this.refundService = refundService;
        this.currentUserService = currentUserService;
        this.bookingProperties = bookingProperties;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public List<ShowSeat> getShowSeatMap(Long showId) {
        validateShowExists(showId);
        return showSeatRepository.findByShowIdWithSeat(showId);
    }

    @Transactional
    public Booking holdSeats(Long showId, List<Long> showSeatIds) {
        if (showSeatIds == null || showSeatIds.isEmpty()) {
            throw new BookingValidationException("At least one seat must be selected.");
        }

        User user = currentUserService.getCurrentUser();
        Show show = validateShowExists(showId);
        LocalDateTime holdExpiresAt = LocalDateTime.now().plusMinutes(bookingProperties.getHoldDurationMinutes());

        List<ShowSeat> showSeats = showSeatRepository.findByShowIdAndIdIn(showId, showSeatIds);
        if (showSeats.size() != showSeatIds.size()) {
            throw new ResourceNotFoundException("One or more seats were not found for this show.");
        }

        showSeats.forEach(showSeat -> holdSeat(showSeat, user, holdExpiresAt));

        List<Seat> seats = showSeats.stream().map(ShowSeat::getSeat).toList();
        PricingService.PriceBreakdown priceBreakdown = pricingService.calculatePrice(show, seats, null);

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setShow(show);
        booking.setStatus(BookingStatus.PENDING_PAYMENT);
        booking.setTotalAmount(priceBreakdown.getTotal());
        booking.setHoldExpiresAt(holdExpiresAt);
        booking.setCreatedAt(LocalDateTime.now());
        Booking savedBooking = bookingRepository.save(booking);

        showSeats.forEach(showSeat -> {
            BookingSeat bookingSeat = new BookingSeat();
            bookingSeat.setBooking(savedBooking);
            bookingSeat.setShowSeat(showSeat);
            bookingSeatRepository.save(bookingSeat);
        });

        log.info("User {} held {} seats for show {}", user.getUsername(), showSeatIds.size(), showId);
        return bookingRepository.findDetailedById(savedBooking.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found after creation."));
    }

    @Transactional
    public Booking confirmBooking(Long bookingId, String discountCodeValue, String paymentMethod) {
        User user = currentUserService.getCurrentUser();
        Booking booking = bookingRepository.findDetailedById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + bookingId));

        validateBookingOwnership(booking, user);
        validatePendingBooking(booking);
        validateHoldNotExpired(booking);

        List<ShowSeat> heldSeats = booking.getBookingSeats().stream()
                .map(BookingSeat::getShowSeat)
                .toList();

        heldSeats.forEach(showSeat -> validateSeatHeldByUser(showSeat, user));

        List<Seat> seats = heldSeats.stream().map(ShowSeat::getSeat).toList();
        PricingService.PriceBreakdown priceBreakdown = pricingService.calculatePrice(booking.getShow(), seats, discountCodeValue);

        DiscountCode discountCode = priceBreakdown.getDiscountCodeOptional().orElse(null);
        if (discountCode != null) {
            discountCode.setCurrentUses(discountCode.getCurrentUses() + 1);
            discountCodeRepository.save(discountCode);
            booking.setDiscountCode(discountCode);
        }

        booking.setTotalAmount(priceBreakdown.getTotal());
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setHoldExpiresAt(null);
        bookingRepository.save(booking);

        heldSeats.forEach(this::confirmSeat);

        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setAmount(priceBreakdown.getTotal());
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setPaymentMethod(paymentMethod);
        payment.setPaidAt(LocalDateTime.now());
        paymentRepository.save(payment);

        eventPublisher.publishEvent(new BookingConfirmedEvent(
                this,
                booking.getId(),
                user.getEmail(),
                booking.getShow().getMovieTitle()
        ));

        log.info("Booking {} confirmed for user {}", bookingId, user.getUsername());
        return bookingRepository.findDetailedById(booking.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found after confirmation."));
    }

    @Transactional
    public Booking cancelBooking(Long bookingId) {
        User user = currentUserService.getCurrentUser();
        Booking booking = bookingRepository.findDetailedById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + bookingId));

        validateBookingOwnership(booking, user);

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BookingValidationException("Only confirmed bookings can be cancelled.");
        }

        BigDecimal refundAmount = refundService.calculateRefundAmount(booking);
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelledAt(LocalDateTime.now());
        booking.setRefundAmount(refundAmount);
        bookingRepository.save(booking);

        booking.getBookingSeats().stream()
                .map(BookingSeat::getShowSeat)
                .forEach(this::releaseSeat);

        log.info("Booking {} cancelled. Refund amount: {}", bookingId, refundAmount);
        return booking;
    }

    @Transactional(readOnly = true)
    public List<Booking> getBookingHistory() {
        User user = currentUserService.getCurrentUser();
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
    }

    @Transactional(readOnly = true)
    public Booking getBooking(Long bookingId) {
        User user = currentUserService.getCurrentUser();
        Booking booking = bookingRepository.findDetailedById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + bookingId));
        validateBookingOwnership(booking, user);
        return booking;
    }

    private void holdSeat(ShowSeat showSeat, User user, LocalDateTime holdExpiresAt) {
        if (showSeat.getStatus() != ShowSeatStatus.AVAILABLE) {
            throw new SeatUnavailableException("Seat " + formatSeatLabel(showSeat) + " is not available.");
        }

        showSeat.setStatus(ShowSeatStatus.HELD);
        showSeat.setHeldBy(user);
        showSeat.setHoldExpiresAt(holdExpiresAt);
        showSeatRepository.save(showSeat);
    }

    private void confirmSeat(ShowSeat showSeat) {
        showSeat.setStatus(ShowSeatStatus.BOOKED);
        showSeat.setHeldBy(null);
        showSeat.setHoldExpiresAt(null);
        showSeatRepository.save(showSeat);
    }

    private void releaseSeat(ShowSeat showSeat) {
        showSeat.setStatus(ShowSeatStatus.AVAILABLE);
        showSeat.setHeldBy(null);
        showSeat.setHoldExpiresAt(null);
        showSeatRepository.save(showSeat);
    }

    private void validateSeatHeldByUser(ShowSeat showSeat, User user) {
        if (showSeat.getStatus() != ShowSeatStatus.HELD
                || showSeat.getHeldBy() == null
                || !Objects.equals(showSeat.getHeldBy().getId(), user.getId())) {
            throw new SeatUnavailableException("Seat hold is invalid or owned by another user.");
        }

        if (showSeat.getHoldExpiresAt() != null && showSeat.getHoldExpiresAt().isBefore(LocalDateTime.now())) {
            throw new HoldExpiredException("Seat hold has expired. Please select seats again.");
        }
    }

    private void validateBookingOwnership(Booking booking, User user) {
        if (!Objects.equals(booking.getUser().getId(), user.getId())) {
            throw new BookingValidationException("You are not authorized to access this booking.");
        }
    }

    private void validatePendingBooking(Booking booking) {
        if (booking.getStatus() != BookingStatus.PENDING_PAYMENT) {
            throw new BookingValidationException("Booking is not in a pending payment state.");
        }
    }

    private void validateHoldNotExpired(Booking booking) {
        if (booking.getHoldExpiresAt() != null && booking.getHoldExpiresAt().isBefore(LocalDateTime.now())) {
            throw new HoldExpiredException("Booking hold has expired. Please select seats again.");
        }
    }

    private Show validateShowExists(Long showId) {
        return showRepository.findById(showId)
                .orElseThrow(() -> new ResourceNotFoundException("Show not found: " + showId));
    }

    private String formatSeatLabel(ShowSeat showSeat) {
        Seat seat = showSeat.getSeat();
        return seat.getRowLabel() + seat.getSeatNumber();
    }
}
