package com.movieticketbooking.domain.model;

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
public class SeatLayout {

    private String seatLayoutID;
    private String name;
    private Theater theater;
    private int totalRows;
    private int seatsPerRow;
}
