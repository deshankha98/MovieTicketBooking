package com.movieticketbooking.service;

import com.movieticketbooking.domain.entity.Booking;
import com.movieticketbooking.domain.entity.RefundPolicy;
import com.movieticketbooking.domain.entity.Show;
import com.movieticketbooking.repository.RefundPolicyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RefundServiceTest {

    @Mock
    private RefundPolicyRepository refundPolicyRepository;

    @InjectMocks
    private RefundService refundService;

    @Test
    void calculatesRefundBasedOnApplicablePolicy() {
        RefundPolicy policy = new RefundPolicy();
        policy.setMinHoursBeforeShow(24);
        policy.setRefundPercent(new BigDecimal("50.00"));
        policy.setActive(true);

        when(refundPolicyRepository.findByActiveTrueOrderByMinHoursBeforeShowDesc())
                .thenReturn(List.of(policy));

        Show show = new Show();
        show.setStartTime(LocalDateTime.now().plusDays(2));

        Booking booking = new Booking();
        booking.setShow(show);
        booking.setTotalAmount(new BigDecimal("200.00"));

        BigDecimal refund = refundService.calculateRefundAmount(booking);

        assertThat(refund).isEqualByComparingTo("100.00");
    }
}
