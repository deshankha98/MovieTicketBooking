package com.movieticketbooking.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateTheaterRequest {

    @NotNull
    private String cityID;

    @NotBlank
    @Size(max = 150)
    private String name;
}
