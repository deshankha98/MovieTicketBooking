package com.movieticketbooking.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookingPayRequest {

    @Size(max = 50)
    private String discountCode;

    @NotBlank
    @Size(max = 50)
    private String paymentMethod;
}
