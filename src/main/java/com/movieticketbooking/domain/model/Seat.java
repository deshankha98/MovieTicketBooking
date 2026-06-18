package com.movieticketbooking.domain.model;

import com.movieticketbooking.domain.enums.SeatTier;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Seat {

    private String seatID;
    private SeatLayout seatLayout;
    private String rowLabel;
    private int seatNumber;
    private SeatTier tier;
}
