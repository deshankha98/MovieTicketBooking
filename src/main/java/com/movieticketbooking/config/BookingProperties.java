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

    private int holdDurationMinutes = 0;
    private int holdDurationSeconds = 4;
    private int reminderHoursBeforeShow = 24;
}
