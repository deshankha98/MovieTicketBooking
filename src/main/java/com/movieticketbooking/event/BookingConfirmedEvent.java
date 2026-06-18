package com.movieticketbooking.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class BookingConfirmedEvent extends ApplicationEvent {

    private final Long bookingId;
    private final String userEmail;
    private final String movieTitle;

    public BookingConfirmedEvent(Object source, Long bookingId, String userEmail, String movieTitle) {
        super(source);
        this.bookingId = bookingId;
        this.userEmail = userEmail;
        this.movieTitle = movieTitle;
    }
}
