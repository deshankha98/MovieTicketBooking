package com.movieticketbooking.service;

import com.movieticketbooking.converter.ModelConverter;
import com.movieticketbooking.domain.enums.RefundType;
import com.movieticketbooking.domain.model.Booking;
import com.movieticketbooking.domain.model.Payment;
import com.movieticketbooking.dto.request.RefundCalculatorDetails;
import com.movieticketbooking.exception.ErrorCode;
import com.movieticketbooking.exception.MovieTicketManagementException;
import com.movieticketbooking.repository.PaymentRepository;
import com.movieticketbooking.repository.RefundPolicyRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Stream;

@Service
public class RefundService {

    private final RefundPolicyRepository refundPolicyRepository;
    private final ModelConverter modelConverter;
    private final PaymentRepository paymentRepository;
    private final RefundCalculatorService refundCalculatorService;

    public RefundService(RefundPolicyRepository refundPolicyRepository, ModelConverter modelConverter, PaymentRepository paymentRepository,
                         RefundCalculatorService refundCalculatorService) {
        this.refundPolicyRepository = refundPolicyRepository;
        this.modelConverter = modelConverter;
        this.paymentRepository = paymentRepository;
        this.refundCalculatorService = refundCalculatorService;
    }

    public BigDecimal calculateRefundAmount(Booking booking) {
        if (booking.getShow().getStartTime().isBefore(LocalDateTime.now())) {
            throw new MovieTicketManagementException(
                    ErrorCode.BOOKING_VALIDATION_ERROR,
                    "Cannot cancel a booking for a show that has already started.");
        }
        Payment payment = paymentRepository.findByBooking_BookingID(booking.getBookingID()).map(modelConverter::toModel).orElse(null);
        if(payment == null) {
            return BigDecimal.ZERO;
        }
        RefundCalculatorDetails refundCalculatorDetails = RefundCalculatorDetails.builder()
                .booking(booking)
                .payment(payment)
                .build();
        Optional<BigDecimal> maxRefundPossible =  Stream.of(RefundType.values()).map(refundType -> refundType.accept(refundCalculatorDetails, refundCalculatorService))
                .max(Comparator.naturalOrder());
        return maxRefundPossible.orElse(BigDecimal.ZERO);
    }
}
