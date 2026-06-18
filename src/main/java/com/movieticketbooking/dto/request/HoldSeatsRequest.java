package com.movieticketbooking.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class HoldSeatsRequest {

    @NotNull
    private String showID;

    @NotEmpty
    private List<String> showSeatIDs;
}
