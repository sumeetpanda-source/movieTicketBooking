package com.example.movieTicketBooking.exception;

public class InvalidShowException extends RuntimeException {
    public InvalidShowException(String message) {
        super(message);
    }

    public InvalidShowException(String message, Throwable cause) {
        super(message, cause);
    }
}
