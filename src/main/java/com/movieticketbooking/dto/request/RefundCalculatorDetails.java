package com.movieticketbooking.dto.request;

import com.movieticketbooking.domain.model.Booking;
import com.movieticketbooking.domain.model.Payment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RefundCalculatorDetails {
    private Payment payment;
    private Booking booking;
}
