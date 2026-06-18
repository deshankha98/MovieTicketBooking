package com.movieticketbooking.dto.response;

import com.movieticketbooking.domain.entity.Booking;
import com.movieticketbooking.domain.entity.City;
import com.movieticketbooking.domain.entity.Show;
import com.movieticketbooking.domain.entity.ShowSeat;
import com.movieticketbooking.domain.entity.Theater;
import com.movieticketbooking.domain.enums.BookingStatus;
import com.movieticketbooking.domain.enums.ShowSeatStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class DtoMapper {

    private DtoMapper() {
    }

    public static CityResponse toCityResponse(City city) {
        CityResponse response = new CityResponse();
        response.setId(city.getId());
        response.setName(city.getName());
        return response;
    }

    public static TheaterResponse toTheaterResponse(Theater theater) {
        TheaterResponse response = new TheaterResponse();
        response.setId(theater.getId());
        response.setName(theater.getName());
        response.setCityId(theater.getCity().getId());
        response.setCityName(theater.getCity().getName());
        return response;
    }

    public static ShowResponse toShowResponse(Show show) {
        ShowResponse response = new ShowResponse();
        response.setId(show.getId());
        response.setMovieTitle(show.getMovieTitle());
        response.setStartTime(show.getStartTime());
        response.setBasePrice(show.getBasePrice());
        response.setTheaterId(show.getTheater().getId());
        response.setTheaterName(show.getTheater().getName());
        response.setCityId(show.getTheater().getCity().getId());
        response.setCityName(show.getTheater().getCity().getName());
        return response;
    }

    public static ShowSeatResponse toShowSeatResponse(ShowSeat showSeat) {
        ShowSeatResponse response = new ShowSeatResponse();
        response.setId(showSeat.getId());
        response.setRowLabel(showSeat.getSeat().getRowLabel());
        response.setSeatNumber(showSeat.getSeat().getSeatNumber());
        response.setTier(showSeat.getSeat().getTier());
        response.setStatus(showSeat.getStatus());
        response.setHoldExpiresAt(showSeat.getHoldExpiresAt());
        return response;
    }

    public static BookingResponse toBookingResponse(Booking booking) {
        BookingResponse response = new BookingResponse();
        response.setId(booking.getId());
        response.setShowId(booking.getShow().getId());
        response.setMovieTitle(booking.getShow().getMovieTitle());
        response.setShowStartTime(booking.getShow().getStartTime());
        response.setTheaterName(booking.getShow().getTheater().getName());
        response.setStatus(booking.getStatus());
        response.setTotalAmount(booking.getTotalAmount());
        response.setHoldExpiresAt(booking.getHoldExpiresAt());
        response.setCreatedAt(booking.getCreatedAt());
        response.setCancelledAt(booking.getCancelledAt());
        response.setRefundAmount(booking.getRefundAmount());
        response.setSeats(booking.getBookingSeats().stream()
                .map(bookingSeat -> toShowSeatResponse(bookingSeat.getShowSeat()))
                .toList());
        return response;
    }

    @Getter
    @Setter
    public static class CityResponse {
        private Long id;
        private String name;
    }

    @Getter
    @Setter
    public static class TheaterResponse {
        private Long id;
        private String name;
        private Long cityId;
        private String cityName;
    }

    @Getter
    @Setter
    public static class ShowResponse {
        private Long id;
        private String movieTitle;
        private LocalDateTime startTime;
        private BigDecimal basePrice;
        private Long theaterId;
        private String theaterName;
        private Long cityId;
        private String cityName;
    }

    @Getter
    @Setter
    public static class ShowSeatResponse {
        private Long id;
        private String rowLabel;
        private int seatNumber;
        private com.movieticketbooking.domain.enums.SeatTier tier;
        private ShowSeatStatus status;
        private LocalDateTime holdExpiresAt;
    }

    @Getter
    @Setter
    public static class BookingResponse {
        private Long id;
        private Long showId;
        private String movieTitle;
        private LocalDateTime showStartTime;
        private String theaterName;
        private BookingStatus status;
        private BigDecimal totalAmount;
        private LocalDateTime holdExpiresAt;
        private LocalDateTime createdAt;
        private LocalDateTime cancelledAt;
        private BigDecimal refundAmount;
        private List<ShowSeatResponse> seats;
    }
}
