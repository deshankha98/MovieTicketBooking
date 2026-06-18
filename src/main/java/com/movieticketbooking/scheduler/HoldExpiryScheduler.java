package com.movieticketbooking.scheduler;

import com.movieticketbooking.config.BookingProperties;
import com.movieticketbooking.domain.entity.Booking;
import com.movieticketbooking.domain.enums.BookingStatus;
import com.movieticketbooking.domain.enums.ShowSeatStatus;
import com.movieticketbooking.event.BookingReminderEvent;
import com.movieticketbooking.repository.BookingRepository;
import com.movieticketbooking.repository.ShowSeatRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
public class HoldExpiryScheduler {

    private final ShowSeatRepository showSeatRepository;
    private final BookingRepository bookingRepository;
    private final BookingProperties bookingProperties;
    private final ApplicationEventPublisher eventPublisher;

    public HoldExpiryScheduler(ShowSeatRepository showSeatRepository,
                               BookingRepository bookingRepository,
                               BookingProperties bookingProperties,
                               ApplicationEventPublisher eventPublisher) {
        this.showSeatRepository = showSeatRepository;
        this.bookingRepository = bookingRepository;
        this.bookingProperties = bookingProperties;
        this.eventPublisher = eventPublisher;
    }

    @Scheduled(fixedDelayString = "${booking.hold-expiry-sweep-ms:30000}")
    @Transactional
    public void releaseExpiredHolds() {
        LocalDateTime now = LocalDateTime.now();
        List<com.movieticketbooking.domain.entity.ShowSeat> expiredSeats =
                showSeatRepository.findByStatusAndHoldExpiresAtBefore(ShowSeatStatus.HELD, now);

        expiredSeats.forEach(showSeat -> {
            showSeat.setStatus(ShowSeatStatus.AVAILABLE);
            showSeat.setHeldBy(null);
            showSeat.setHoldExpiresAt(null);
        });

        if (!expiredSeats.isEmpty()) {
            showSeatRepository.saveAll(expiredSeats);
            log.info("Released {} expired seat holds", expiredSeats.size());
        }
    }

    @Scheduled(fixedDelayString = "${booking.hold-expiry-sweep-ms:30000}")
    @Transactional(readOnly = true)
    public void sendUpcomingShowReminders() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime reminderWindowEnd = now.plusHours(bookingProperties.getReminderHoursBeforeShow());

        List<Booking> upcomingBookings = bookingRepository.findAll().stream()
                .filter(booking -> booking.getStatus() == BookingStatus.CONFIRMED)
                .filter(booking -> !booking.getShow().getStartTime().isBefore(now))
                .filter(booking -> !booking.getShow().getStartTime().isAfter(reminderWindowEnd))
                .toList();

        upcomingBookings.forEach(booking ->
                eventPublisher.publishEvent(new BookingReminderEvent(
                        this,
                        booking.getId(),
                        booking.getUser().getEmail(),
                        booking.getShow().getMovieTitle(),
                        booking.getShow().getStartTime()
                ))
        );
    }
}
