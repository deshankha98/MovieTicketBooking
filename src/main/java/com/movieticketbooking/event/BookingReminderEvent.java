package com.movieticketbooking.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.time.LocalDateTime;

@Getter
public class BookingReminderEvent extends ApplicationEvent {

    private final String bookingID;
    private final String userEmail;
    private final String movieTitle;
    private final LocalDateTime showStartTime;

    public BookingReminderEvent(Object source, String bookingID, String userEmail, String movieTitle, LocalDateTime showStartTime) {
        super(source);
        this.bookingID = bookingID;
        this.userEmail = userEmail;
        this.movieTitle = movieTitle;
        this.showStartTime = showStartTime;
    }
}
