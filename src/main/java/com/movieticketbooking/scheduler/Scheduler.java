package com.movieticketbooking.scheduler;

import com.movieticketbooking.config.BookingProperties;
import com.movieticketbooking.converter.ModelConverter;
import com.movieticketbooking.domain.entity.StoredShowSeat;
import com.movieticketbooking.domain.enums.BookingStatus;
import com.movieticketbooking.domain.enums.ShowSeatStatus;
import com.movieticketbooking.domain.model.Booking;
import com.movieticketbooking.domain.model.ShowSeat;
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
public class Scheduler {

    private final ShowSeatRepository showSeatRepository;
    private final BookingRepository bookingRepository;
    private final BookingProperties bookingProperties;
    private final ApplicationEventPublisher eventPublisher;
    private final ModelConverter modelConverter;

    public Scheduler(ShowSeatRepository showSeatRepository,
                     BookingRepository bookingRepository,
                     BookingProperties bookingProperties,
                     ApplicationEventPublisher eventPublisher,
                     ModelConverter modelConverter) {
        this.showSeatRepository = showSeatRepository;
        this.bookingRepository = bookingRepository;
        this.bookingProperties = bookingProperties;
        this.eventPublisher = eventPublisher;
        this.modelConverter = modelConverter;
    }

    @Scheduled(fixedDelayString = "${booking.hold-expiry-sweep-ms:30000}")
    @Transactional
    public void releaseExpiredHolds() {
        LocalDateTime now = LocalDateTime.now();
        List<ShowSeat> expiredSeats = modelConverter.toShowSeatModels(
                showSeatRepository.findByStatusAndHoldExpiresAtBefore(ShowSeatStatus.HELD, now));

        expiredSeats.forEach(showSeat -> {
            showSeat.setStatus(ShowSeatStatus.AVAILABLE);
            showSeat.setHeldByBookingID(null);
            showSeat.setHoldExpiresAt(null);
        });

        if (!expiredSeats.isEmpty()) {
            List<StoredShowSeat> storedSeats = expiredSeats.stream().map(modelConverter::toStored).toList();
            showSeatRepository.saveAll(storedSeats);
            log.info("Released {} expired seat holds", expiredSeats.size());
        }
    }

    @Scheduled(fixedDelayString = "${booking.booking-notifier-sweep-ms:30000}")
    @Transactional(readOnly = true)
    public void sendUpcomingShowReminders() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime reminderWindowEnd = now.plusHours(bookingProperties.getReminderHoursBeforeShow());

        List<Booking> upcomingBookings = bookingRepository.findAll().stream()
                .map(modelConverter::toModel)
                .filter(booking -> booking.getStatus() == BookingStatus.CONFIRMED)
                .filter(booking -> !booking.getShow().getStartTime().isBefore(now))
                .filter(booking -> !booking.getShow().getStartTime().isAfter(reminderWindowEnd))
                .toList();

        upcomingBookings.forEach(booking ->
                eventPublisher.publishEvent(new BookingReminderEvent(
                        this,
                        booking.getBookingID(),
                        booking.getUser().getEmail(),
                        booking.getShow().getMovieTitle(),
                        booking.getShow().getStartTime()
                ))
        );
    }
}
