package com.movieticketbooking.exception;

import lombok.Getter;

@Getter
public class MovieTicketManagementException extends RuntimeException {

    private final ErrorCode errorCode;

    public MovieTicketManagementException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public static MovieTicketManagementException propagate(Exception e) {
        return new MovieTicketManagementException(ErrorCode.INTERNAL_SERVER_ERROR, e.getLocalizedMessage());
    }
}
