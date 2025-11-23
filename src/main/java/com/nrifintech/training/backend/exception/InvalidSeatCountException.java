package com.nrifintech.training.backend.exception;

public class InvalidSeatCountException extends Exception {
    public InvalidSeatCountException() {
        super("Invalid seat count");
    }
}
