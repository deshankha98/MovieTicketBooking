package com.movieticketbooking.domain.model;

import com.movieticketbooking.domain.enums.ShowSeatStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShowSeat {

    private String showSeatID;
    private Show show;
    private Seat seat;
    private ShowSeatStatus status;
    private String heldByBookingID;
    private LocalDateTime holdExpiresAt;
    private Long version;
}
