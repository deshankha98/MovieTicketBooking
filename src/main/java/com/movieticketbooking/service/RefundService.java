package com.movieticketbooking.service;

import com.movieticketbooking.domain.entity.Booking;
import com.movieticketbooking.domain.entity.RefundPolicy;
import com.movieticketbooking.exception.BookingValidationException;
import com.movieticketbooking.repository.RefundPolicyRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class RefundService {

    private final RefundPolicyRepository refundPolicyRepository;

    public RefundService(RefundPolicyRepository refundPolicyRepository) {
        this.refundPolicyRepository = refundPolicyRepository;
    }

    public BigDecimal calculateRefundAmount(Booking booking) {
        if (booking.getShow().getStartTime().isBefore(LocalDateTime.now())) {
            throw new BookingValidationException("Cannot cancel a booking for a show that has already started.");
        }

        long hoursBeforeShow = Duration.between(LocalDateTime.now(), booking.getShow().getStartTime()).toHours();
        List<RefundPolicy> policies = refundPolicyRepository.findByActiveTrueOrderByMinHoursBeforeShowDesc();

        RefundPolicy applicablePolicy = policies.stream()
                .filter(policy -> hoursBeforeShow >= policy.getMinHoursBeforeShow())
                .findFirst()
                .orElseThrow(() -> new BookingValidationException("No refund policy applies for this cancellation window."));

        return booking.getTotalAmount()
                .multiply(applicablePolicy.getRefundPercent())
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }
}
