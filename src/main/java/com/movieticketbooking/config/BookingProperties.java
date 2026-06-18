package com.movieticketbooking.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "booking")
public class BookingProperties {

    private int holdDurationMinutes = 10;
    private long holdExpirySweepMs = 30_000L;
    private int reminderHoursBeforeShow = 24;
}
