package com.movieticketbooking.service;

import com.movieticketbooking.converter.ModelConverter;
import com.movieticketbooking.domain.enums.RefundType;
import com.movieticketbooking.domain.model.Booking;
import com.movieticketbooking.domain.model.ExpiryByTimeRefundPolicy;
import com.movieticketbooking.dto.request.RefundCalculatorDetails;
import com.movieticketbooking.exception.ErrorCode;
import com.movieticketbooking.exception.MovieTicketManagementException;
import com.movieticketbooking.repository.RefundPolicyRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class RefundCalculatorService implements RefundType.RefundTypeVisitor<BigDecimal, RefundCalculatorDetails> {

    private final RefundPolicyRepository refundPolicyRepository;
    private final ModelConverter modelConverter;

    public RefundCalculatorService(RefundPolicyRepository refundPolicyRepository, ModelConverter modelConverter) {
        this.refundPolicyRepository = refundPolicyRepository;
        this.modelConverter = modelConverter;
    }

    @Override
    public BigDecimal visitExpiryByTime(RefundCalculatorDetails data) {
        Booking booking = data.getBooking();
        long hoursBeforeShow = Duration.between(LocalDateTime.now(), booking.getShow().getStartTime()).toHours();
        List<ExpiryByTimeRefundPolicy> policies = refundPolicyRepository
                .findActiveExpiryByTimePoliciesOrderByMinHoursBeforeShowDesc().stream()
                .map(stored -> (ExpiryByTimeRefundPolicy) modelConverter.toModel(stored))
                .toList();

        return policies.stream()
                .filter(policy -> hoursBeforeShow >= policy.getMinHoursBeforeShow())
                .max(Comparator.comparing(ExpiryByTimeRefundPolicy::getRefundPercentage))
                .map(applicablePolicy -> booking.getTotalAmount()
                        .multiply(applicablePolicy.getRefundPercentage())
                        .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP))
                .orElse(BigDecimal.ZERO);
    }
}
