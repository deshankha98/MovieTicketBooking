package com.movieticketbooking.controller;

import com.movieticketbooking.dto.request.BookingPayRequest;
import com.movieticketbooking.dto.request.HoldSeatsRequest;
import com.movieticketbooking.dto.response.DtoMapper;
import com.movieticketbooking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@PreAuthorize("hasRole('CUSTOMER')")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/hold")
    @ResponseStatus(HttpStatus.CREATED)
    public DtoMapper.BookingResponse holdSeats(@Valid @RequestBody HoldSeatsRequest request) {
        return DtoMapper.toBookingResponse(bookingService.holdSeats(request.getShowID(), request.getShowSeatIDs()));
    }

    @PostMapping("/{bookingID}/pay")
    public DtoMapper.PaymentResponse payForBooking(@PathVariable String bookingID, @Valid @RequestBody BookingPayRequest bookingPayRequest) {
        return DtoMapper.toPaymentResponse(bookingService.payForBooking(
                bookingID, bookingPayRequest.getDiscountCode(), bookingPayRequest.getPaymentMethod()
        ));
    }

    @PostMapping("/{bookingID}/confirm")
    public DtoMapper.BookingResponse confirmBooking(@PathVariable String bookingID) {
        return DtoMapper.toBookingResponse(bookingService.confirmBooking(
                bookingID
        ));
    }

    @PostMapping("/{bookingID}/cancel")
    public DtoMapper.BookingResponse cancelBooking(@PathVariable String bookingID) {
        return DtoMapper.toBookingResponse(bookingService.cancelBooking(bookingID));
    }

    @GetMapping
    public List<DtoMapper.BookingResponse> getMyBookings() {
        return bookingService.getBookingHistory().stream()
                .map(DtoMapper::toBookingResponse)
                .toList();
    }

    @GetMapping("/{bookingID}")
    public DtoMapper.BookingResponse getBooking(@PathVariable String bookingID) {
        return DtoMapper.toBookingResponse(bookingService.getBooking(bookingID));
    }
}
