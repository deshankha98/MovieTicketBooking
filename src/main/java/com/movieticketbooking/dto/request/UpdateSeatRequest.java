package com.movieticketbooking.dto.request;

import com.movieticketbooking.domain.enums.SeatTier;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateSeatRequest {
    @NotNull
    private String seatID;
    @NotEmpty
    private String seatLayoutID;
    @NotEmpty
    private String rowLabel;
    private int seatNumber;
    @NotNull
    private SeatTier seatTier;
}
