package com.movieticketbooking.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class NotificationListener {

    @Async("notificationExecutor")
    @EventListener
    public void onBookingConfirmed(BookingConfirmedEvent event) {
        log.info("Sending booking confirmation email to {} for booking {} - movie: {}",
                event.getUserEmail(), event.getBookingID(), event.getMovieTitle());
    }

    @Async("notificationExecutor")
    @EventListener
    public void onBookingReminder(BookingReminderEvent event) {
        log.info("Sending show reminder to {} for booking {} - movie: {} at {}",
                event.getUserEmail(), event.getBookingID(), event.getMovieTitle(), event.getShowStartTime());
    }
}
