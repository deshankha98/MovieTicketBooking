package com.movieticketbooking.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    NOT_FOUND("not_found", HttpStatus.NOT_FOUND),
    HOLD_EXPIRED("hold_expired", HttpStatus.GONE),
    INVALID_DISCOUNT("invalid_discount", HttpStatus.BAD_REQUEST),
    BOOKING_VALIDATION_ERROR("booking_validation_error", HttpStatus.BAD_REQUEST),
    SEAT_UNAVAILABLE("seat_unavailable", HttpStatus.CONFLICT),
    SEAT_HOLD_INVALID("seat_hold_invalid", HttpStatus.CONFLICT),
    INTERNAL_SERVER_ERROR("internal_server_error", HttpStatus.INTERNAL_SERVER_ERROR),
    SEAT_LAYOUT_NOT_FOUND("seat_layout_not_found", HttpStatus.NOT_FOUND);

    private final String code;
    private final HttpStatus httpStatus;
}
