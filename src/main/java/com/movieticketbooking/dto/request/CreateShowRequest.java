package com.movieticketbooking.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class CreateShowRequest {

    @NotNull
    private String theaterID;

    @NotBlank
    @Size(max = 200)
    private String movieTitle;

    @NotNull
    private LocalDateTime startTime;

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal basePrice;
}
