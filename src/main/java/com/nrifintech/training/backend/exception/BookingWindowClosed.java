package com.nrifintech.training.backend.exception;

public class BookingWindowClosed extends Exception {
    public BookingWindowClosed() {
        super("Booking window is closed");
    }
}
