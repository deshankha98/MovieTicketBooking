package com.movieticketbooking.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Show {

    private String showID;
    private String movieTitle;
    private LocalDateTime startTime;
    private BigDecimal basePrice;
    private Theater theater;
}
