package com.movieticketbooking.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.time.LocalDateTime;

@Getter
public class BookingReminderEvent extends ApplicationEvent {

    private final Long bookingId;
    private final String userEmail;
    private final String movieTitle;
    private final LocalDateTime showStartTime;

    public BookingReminderEvent(Object source, Long bookingId, String userEmail, String movieTitle, LocalDateTime showStartTime) {
        super(source);
        this.bookingId = bookingId;
        this.userEmail = userEmail;
        this.movieTitle = movieTitle;
        this.showStartTime = showStartTime;
    }
}
