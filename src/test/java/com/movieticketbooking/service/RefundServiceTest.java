package com.movieticketbooking.service;

import com.movieticketbooking.converter.ModelConverter;
import com.movieticketbooking.domain.entity.StoredPayment;
import com.movieticketbooking.domain.enums.PaymentStatus;
import com.movieticketbooking.domain.model.Booking;
import com.movieticketbooking.domain.model.Payment;
import com.movieticketbooking.domain.model.Show;
import com.movieticketbooking.dto.request.RefundCalculatorDetails;
import com.movieticketbooking.repository.PaymentRepository;
import com.movieticketbooking.repository.RefundPolicyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RefundServiceTest {

    private static final String BOOKING_ID = "11111111-1111-1111-1111-111111111111";
    private static final String PAYMENT_ID = "22222222-2222-2222-2222-222222222222";

    @Mock
    private RefundPolicyRepository refundPolicyRepository;

    @Mock
    private ModelConverter modelConverter;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private RefundCalculatorService refundCalculatorService;

    @InjectMocks
    private RefundService refundService;

    @Test
    void calculatesRefundBasedOnApplicablePolicy() {
        Show show = Show.builder().startTime(LocalDateTime.now().plusDays(2)).build();
        Booking booking = Booking.builder()
                .bookingID(BOOKING_ID)
                .show(show)
                .totalAmount(BigDecimal.valueOf(200.00))
                .build();
        StoredPayment storedPayment = StoredPayment.builder()
                .paymentID(PAYMENT_ID)
                .status(PaymentStatus.SUCCESS)
                .amount(booking.getTotalAmount())
                .build();
        Payment payment = Payment.builder()
                .paymentID(storedPayment.getPaymentID())
                .amount(storedPayment.getAmount())
                .status(storedPayment.getStatus())
                .build();

        when(paymentRepository.findByBooking_BookingID(booking.getBookingID())).thenReturn(Optional.of(storedPayment));
        when(modelConverter.toModel(storedPayment)).thenReturn(payment);
        when(refundCalculatorService.visitExpiryByTime(any(RefundCalculatorDetails.class)))
                .thenReturn(new BigDecimal("100.00"));

        BigDecimal refund = refundService.calculateRefundAmount(booking);

        assertThat(refund).isEqualByComparingTo("100.00");
    }
}
