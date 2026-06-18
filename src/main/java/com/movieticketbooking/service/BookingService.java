package com.movieticketbooking.service;

import com.movieticketbooking.config.BookingProperties;
import com.movieticketbooking.converter.ModelConverter;
import com.movieticketbooking.domain.entity.StoredBooking;
import com.movieticketbooking.domain.enums.BookingStatus;
import com.movieticketbooking.domain.enums.PaymentStatus;
import com.movieticketbooking.domain.enums.ShowSeatStatus;
import com.movieticketbooking.domain.model.Booking;
import com.movieticketbooking.domain.model.BookingSeat;
import com.movieticketbooking.domain.model.DiscountCode;
import com.movieticketbooking.domain.model.Payment;
import com.movieticketbooking.domain.model.Seat;
import com.movieticketbooking.domain.model.Show;
import com.movieticketbooking.domain.model.ShowSeat;
import com.movieticketbooking.domain.model.User;
import com.movieticketbooking.event.BookingConfirmedEvent;
import com.movieticketbooking.exception.ErrorCode;
import com.movieticketbooking.exception.MovieTicketManagementException;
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
    private final ModelConverter modelConverter;
    private final IDGeneratorService idGeneratorService;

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
                          ApplicationEventPublisher eventPublisher,
                          ModelConverter modelConverter,
                          IDGeneratorService idGeneratorService) {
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
        this.modelConverter = modelConverter;
        this.idGeneratorService = idGeneratorService;
    }

    @Transactional(readOnly = true)
    public List<ShowSeat> getShowSeatMap(String showID) {
        validateShowExists(showID);
        return modelConverter.toShowSeatModels(showSeatRepository.findByShowIdWithSeat(showID));
    }

    @Transactional
    public Booking holdSeats(String showID, List<String> showSeatIDs) {
        if (showSeatIDs == null || showSeatIDs.isEmpty()) {
            throw new MovieTicketManagementException(
                    ErrorCode.BOOKING_VALIDATION_ERROR, "At least one seat must be selected.");
        }

        User user = currentUserService.getCurrentUser();
        Show show = validateShowExists(showID);

        List<ShowSeat> showSeats = modelConverter.toShowSeatModels(
                showSeatRepository.findByShowIdAndIdInWithSeat(showID, showSeatIDs));
        if (showSeats.size() != showSeatIDs.size()) {
            throw new MovieTicketManagementException(
                    ErrorCode.NOT_FOUND, "One or more seats were not found for this show.");
        }

        List<Seat> seats = showSeats.stream().map(ShowSeat::getSeat).toList();
        PricingService.PriceBreakdown priceBreakdown = pricingService.calculatePrice(show, seats, null);
        LocalDateTime holdExpiresAt = LocalDateTime.now().plusMinutes(bookingProperties.getHoldDurationMinutes())
                .plusSeconds(bookingProperties.getHoldDurationSeconds());

        String bookingID = idGeneratorService.createID();
        Booking booking = Booking.builder()
                .bookingID(bookingID)
                .user(user)
                .show(show)
                .status(BookingStatus.PENDING_PAYMENT)
                .totalAmount(priceBreakdown.getTotal())
                .holdExpiresAt(holdExpiresAt)
                .createdAt(LocalDateTime.now())
                .build();

        StoredBooking savedBooking = bookingRepository.save(modelConverter.toStored(booking));

        showSeats.forEach(showSeat -> holdSeat(showSeat, savedBooking.getBookingID(), holdExpiresAt));

        showSeats.forEach(showSeat -> {
            BookingSeat bookingSeat = BookingSeat.builder()
                    .booking(Booking.builder().bookingID(savedBooking.getBookingID()).build())
                    .showSeat(showSeat)
                    .build();
            if (bookingSeat.getBookingSeatID() == null || bookingSeat.getBookingSeatID().isBlank()) {
                bookingSeat.setBookingSeatID(idGeneratorService.createID());
            }
            bookingSeatRepository.save(modelConverter.toStored(bookingSeat));
        });
        bookingSeatRepository.flush();

        log.info("User {} held {} seats for show {}", user.getUsername(), showSeatIDs.size(), showID);
        return bookingRepository.findDetailedById(savedBooking.getBookingID())
                .map(modelConverter::toModel)
                .orElseThrow(() -> new MovieTicketManagementException(
                        ErrorCode.NOT_FOUND, "Booking not found after creation."));
    }

    @Transactional
    public Payment payForBooking(String bookingID, String discountCodeValue, String paymentMethod) {
        User user = currentUserService.getCurrentUser();
        Booking booking = bookingRepository.findDetailedById(bookingID)
                .map(modelConverter::toModel)
                .orElseThrow(() -> new MovieTicketManagementException(
                        ErrorCode.NOT_FOUND, "Booking not found: " + bookingID));

        validateBookingOwnership(booking, user);
        validatePendingBooking(booking);

        List<ShowSeat> heldSeats = booking.getBookingSeats().stream()
                .map(BookingSeat::getShowSeat)
                .toList();

        List<Seat> seats = heldSeats.stream().map(ShowSeat::getSeat).toList();
        PricingService.PriceBreakdown priceBreakdown = pricingService.calculatePrice(booking.getShow(), seats, discountCodeValue);

        DiscountCode discountCode = priceBreakdown.getDiscountCodeOptional().orElse(null);
        if (discountCode != null) {
            discountCode.setCurrentUses(discountCode.getCurrentUses() + 1);
            discountCodeRepository.save(modelConverter.toStored(discountCode));
            booking.setDiscountCode(discountCode);
        }

        booking.setTotalAmount(priceBreakdown.getTotal());
        booking.setDiscountCode(discountCode);
        booking.setStatus(BookingStatus.PAYMENT_COMPLETED);
        booking.setHoldExpiresAt(null);
        bookingRepository.save(modelConverter.toStored(booking));

        Payment payment = Payment.builder()
                .paymentID(idGeneratorService.createID())
                .booking(booking)
                .amount(priceBreakdown.getTotal())
                .status(PaymentStatus.SUCCESS)
                .paymentMethod(paymentMethod)
                .paidAt(LocalDateTime.now())
                .build();

        paymentRepository.save(modelConverter.toStored(payment));

        return payment;
    }

    @Transactional
    public Booking confirmBooking(String bookingID) {
        User user = currentUserService.getCurrentUser();
        Booking booking = bookingRepository.findDetailedById(bookingID)
                .map(modelConverter::toModel)
                .orElseThrow(() -> new MovieTicketManagementException(
                        ErrorCode.NOT_FOUND, "Booking not found: " + bookingID));

        validateBookingOwnership(booking, user);
        validatePaymentCompletedBooking(booking);

        List<ShowSeat> heldSeats = booking.getBookingSeats().stream()
                .map(BookingSeat::getShowSeat)
                .toList();
        try{
            heldSeats.forEach(showSeat -> validateSeatHeldByBooking(showSeat, booking));
        }catch(MovieTicketManagementException me) {
            booking.setStatus(BookingStatus.PENDING_REFUND);
            // call refund service
            bookingRepository.save(modelConverter.toStored(booking));
            return booking;
        }catch (Exception e) {
            log.error("Exception occurred while validating booking hold for bookingId: {}", bookingID);
            throw MovieTicketManagementException.propagate(e);
        }
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setHoldExpiresAt(null);
        bookingRepository.save(modelConverter.toStored(booking));

        heldSeats.forEach(this::confirmSeat);

        eventPublisher.publishEvent(new BookingConfirmedEvent(
                this,
                booking.getBookingID(),
                user.getEmail(),
                booking.getShow().getMovieTitle()
        ));

        log.info("Booking {} confirmed for user {}", bookingID, user.getUsername());
        return bookingRepository.findDetailedById(booking.getBookingID())
                .map(modelConverter::toModel)
                .orElseThrow(() -> new MovieTicketManagementException(
                        ErrorCode.NOT_FOUND, "Booking not found after confirmation."));
    }

    @Transactional
    public Booking cancelBooking(String bookingID) {
        User user = currentUserService.getCurrentUser();
        Booking booking = bookingRepository.findDetailedById(bookingID)
                .map(modelConverter::toModel)
                .orElseThrow(() -> new MovieTicketManagementException(
                        ErrorCode.NOT_FOUND, "Booking not found: " + bookingID));

        validateBookingOwnership(booking, user);

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new MovieTicketManagementException(
                    ErrorCode.BOOKING_VALIDATION_ERROR, "Only confirmed bookings can be cancelled.");
        }

        BigDecimal refundAmount = refundService.calculateRefundAmount(booking);
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancelledAt(LocalDateTime.now());
        booking.setRefundAmount(refundAmount);
        bookingRepository.save(modelConverter.toStored(booking));

        booking.getBookingSeats().stream()
                .map(BookingSeat::getShowSeat)
                .forEach(this::releaseSeat);

        log.info("Booking {} cancelled. Refund amount: {}", bookingID, refundAmount);
        return booking;
    }

    @Transactional(readOnly = true)
    public List<Booking> getBookingHistory() {
        User user = currentUserService.getCurrentUser();
        return modelConverter.toBookingModels(
                bookingRepository.findByUser_UserIDOrderByCreatedAtDesc(user.getUserID()));
    }

    @Transactional(readOnly = true)
    public Booking getBooking(String bookingID) {
        User user = currentUserService.getCurrentUser();
        Booking booking = bookingRepository.findDetailedById(bookingID)
                .map(modelConverter::toModel)
                .orElseThrow(() -> new MovieTicketManagementException(
                        ErrorCode.NOT_FOUND, "Booking not found: " + bookingID));
        validateBookingOwnership(booking, user);
        return booking;
    }

    private void holdSeat(ShowSeat showSeat, String bookingID, LocalDateTime holdExpiresAt) {
        if (showSeat.getStatus() != ShowSeatStatus.AVAILABLE) {
            throw new MovieTicketManagementException(
                    ErrorCode.SEAT_UNAVAILABLE,
                    "Seat " + formatSeatLabel(showSeat) + " is not available.");
        }

        showSeat.setStatus(ShowSeatStatus.HELD);
        showSeat.setHeldByBookingID(bookingID);
        showSeat.setHoldExpiresAt(holdExpiresAt);
        showSeatRepository.save(modelConverter.toStored(showSeat));
    }

    private void confirmSeat(ShowSeat showSeat) {
        showSeat.setStatus(ShowSeatStatus.BOOKED);
        showSeat.setHeldByBookingID(null);
        showSeat.setHoldExpiresAt(null);
        showSeatRepository.save(modelConverter.toStored(showSeat));
    }

    private void releaseSeat(ShowSeat showSeat) {
        showSeat.setStatus(ShowSeatStatus.AVAILABLE);
        showSeat.setHeldByBookingID(null);
        showSeat.setHoldExpiresAt(null);
        showSeatRepository.save(modelConverter.toStored(showSeat));
    }

    private void validateSeatHeldByBooking(ShowSeat showSeat, Booking booking) {
        if (showSeat.getStatus() != ShowSeatStatus.HELD
                || showSeat.getHeldByBookingID() == null
                || !Objects.equals(showSeat.getHeldByBookingID(), booking.getBookingID())) {
            throw new MovieTicketManagementException(
                    ErrorCode.SEAT_HOLD_INVALID,
                    "Seat hold is invalid or does not belong to this booking.");
        }

        if (showSeat.getHoldExpiresAt() != null && showSeat.getHoldExpiresAt().isBefore(LocalDateTime.now())) {
            throw new MovieTicketManagementException(
                    ErrorCode.HOLD_EXPIRED, "Seat hold has expired. Please select seats again.");
        }
    }

    private void validateBookingOwnership(Booking booking, User user) {
        if (!Objects.equals(booking.getUser().getUserID(), user.getUserID())) {
            throw new MovieTicketManagementException(
                    ErrorCode.BOOKING_VALIDATION_ERROR, "You are not authorized to access this booking.");
        }
    }

    private void validatePendingBooking(Booking booking) {
        if (booking.getStatus() != BookingStatus.PENDING_PAYMENT) {
            throw new MovieTicketManagementException(
                    ErrorCode.BOOKING_VALIDATION_ERROR, "Booking is not in a pending payment state.");
        }
    }

    private void validatePaymentCompletedBooking(Booking booking) {
        if (booking.getStatus() != BookingStatus.PAYMENT_COMPLETED) {
            throw new MovieTicketManagementException(
                    ErrorCode.BOOKING_VALIDATION_ERROR, "Booking is not in a payment completed state.");
        }
    }

    private Show validateShowExists(String showID) {
        return showRepository.findById(showID)
                .map(modelConverter::toModelWithTheaterAndCity)
                .orElseThrow(() -> new MovieTicketManagementException(
                        ErrorCode.NOT_FOUND, "Show not found: " + showID));
    }

    private String formatSeatLabel(ShowSeat showSeat) {
        Seat seat = showSeat.getSeat();
        return seat.getRowLabel() + seat.getSeatNumber();
    }
}
