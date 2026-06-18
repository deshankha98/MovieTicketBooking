package com.movieticketbooking.domain.model;

import com.movieticketbooking.domain.enums.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Booking {

    private String bookingID;
    private User user;
    private Show show;
    private BookingStatus status;
    private BigDecimal totalAmount;
    private DiscountCode discountCode;
    private LocalDateTime holdExpiresAt;
    private LocalDateTime createdAt;
    private LocalDateTime cancelledAt;
    private BigDecimal refundAmount;
    @Builder.Default
    private List<BookingSeat> bookingSeats = new ArrayList<>();
}
