package com.movieticketbooking.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class BookingConfirmedEvent extends ApplicationEvent {

    private final String bookingID;
    private final String userEmail;
    private final String movieTitle;

    public BookingConfirmedEvent(Object source, String bookingID, String userEmail, String movieTitle) {
        super(source);
        this.bookingID = bookingID;
        this.userEmail = userEmail;
        this.movieTitle = movieTitle;
    }
}
