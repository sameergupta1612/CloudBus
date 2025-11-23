package com.nrifintech.training.backend.exception;

public class SeatUnavailableException extends Exception {
    public SeatUnavailableException() {
        super("Seat is not available. Please try again with a different slot or date.");
    }
}
