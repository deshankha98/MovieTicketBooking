package com.movieticketbooking.dto.response;

import com.movieticketbooking.domain.enums.BookingStatus;
import com.movieticketbooking.domain.enums.PaymentStatus;
import com.movieticketbooking.domain.enums.ShowSeatStatus;
import com.movieticketbooking.domain.model.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class DtoMapper {

    private DtoMapper() {
    }

    public static CityResponse toCityResponse(City city) {
        return CityResponse.builder()
                .cityID(city.getCityID())
                .name(city.getName())
                .build();
    }

    public static TheaterResponse toTheaterResponse(Theater theater) {
        return TheaterResponse.builder()
                .theaterID(theater.getTheaterID())
                .name(theater.getName())
                .cityID(theater.getCity().getCityID())
                .cityName(theater.getCity().getName())
                .build();
    }

    public static ShowResponse toShowResponse(Show show) {
        return ShowResponse.builder()
                .showID(show.getShowID())
                .movieTitle(show.getMovieTitle())
                .startTime(show.getStartTime())
                .basePrice(show.getBasePrice())
                .theaterID(show.getTheater().getTheaterID())
                .theaterName(show.getTheater().getName())
                .cityID(show.getTheater().getCity().getCityID())
                .cityName(show.getTheater().getCity().getName())
                .build();
    }

    public static ShowSeatResponse toShowSeatResponse(ShowSeat showSeat) {
        return ShowSeatResponse.builder()
                .showSeatID(showSeat.getShowSeatID())
                .rowLabel(showSeat.getSeat().getRowLabel())
                .seatNumber(showSeat.getSeat().getSeatNumber())
                .tier(showSeat.getSeat().getTier())
                .status(showSeat.getStatus())
                .holdExpiresAt(showSeat.getHoldExpiresAt())
                .build();
    }

    public static SeatResponse toSeatResponse(com.movieticketbooking.domain.model.Seat seat) {
        return SeatResponse.builder()
                .seatID(seat.getSeatID())
                .seatLayoutID(seat.getSeatLayout().getSeatLayoutID())
                .rowLabel(seat.getRowLabel())
                .seatNumber(seat.getSeatNumber())
                .tier(seat.getTier())
                .build();
    }

    public static BookingResponse toBookingResponse(Booking booking) {
        var show = booking.getShow();
        var theater = show != null ? show.getTheater() : null;
        var discountCode = booking.getDiscountCode();
        return BookingResponse.builder()
                .bookingID(booking.getBookingID())
                .showID(show != null ? show.getShowID() : null)
                .movieTitle(show != null ? show.getMovieTitle() : null)
                .showStartTime(show != null ? show.getStartTime() : null)
                .theaterName(theater != null ? theater.getName() : null)
                .status(booking.getStatus())
                .totalAmount(booking.getTotalAmount())
                .discountCode(discountCode != null ? discountCode.getCode() : null)
                .holdExpiresAt(booking.getHoldExpiresAt())
                .createdAt(booking.getCreatedAt())
                .cancelledAt(booking.getCancelledAt())
                .refundAmount(booking.getRefundAmount())
                .seats(booking.getBookingSeats() == null ? List.of() : booking.getBookingSeats().stream()
                        .map(bookingSeat -> toShowSeatResponse(bookingSeat.getShowSeat()))
                        .toList())
                .build();
    }

    public static PaymentResponse toPaymentResponse(Payment payment) {
        return PaymentResponse.builder()
                .paymentID(payment.getPaymentID())
                .amount(payment.getAmount())
                .paymentMethod(payment.getPaymentMethod())
                .paidAt(payment.getPaidAt())
                .status(payment.getStatus())
                .build();
    }

    @Getter
    @Setter
    @lombok.Builder
    public static class CityResponse {
        private String cityID;
        private String name;
    }

    @Getter
    @Setter
    @lombok.Builder
    public static class TheaterResponse {
        private String theaterID;
        private String name;
        private String cityID;
        private String cityName;
    }

    @Getter
    @Setter
    @lombok.Builder
    public static class ShowResponse {
        private String showID;
        private String movieTitle;
        private LocalDateTime startTime;
        private BigDecimal basePrice;
        private String theaterID;
        private String theaterName;
        private String cityID;
        private String cityName;
    }

    @Getter
    @Setter
    @lombok.Builder
    public static class ShowSeatResponse {
        private String showSeatID;
        private String rowLabel;
        private int seatNumber;
        private com.movieticketbooking.domain.enums.SeatTier tier;
        private ShowSeatStatus status;
        private LocalDateTime holdExpiresAt;
    }

    @Getter
    @Setter
    @lombok.Builder
    public static class SeatResponse {
        private String seatID;
        private String seatLayoutID;
        private String rowLabel;
        private int seatNumber;
        private com.movieticketbooking.domain.enums.SeatTier tier;
    }

    @Getter
    @Setter
    @lombok.Builder
    public static class BookingResponse {
        private String bookingID;
        private String showID;
        private String movieTitle;
        private LocalDateTime showStartTime;
        private String theaterName;
        private BookingStatus status;
        private BigDecimal totalAmount;
        private String discountCode;
        private LocalDateTime holdExpiresAt;
        private LocalDateTime createdAt;
        private LocalDateTime cancelledAt;
        private BigDecimal refundAmount;
        private List<ShowSeatResponse> seats;
    }

    @Getter
    @Setter
    @lombok.Builder
    public static class PaymentResponse {
        private String paymentID;
        private BigDecimal amount;
        private PaymentStatus status;
        private String paymentMethod;
        private LocalDateTime paidAt;
    }
}
