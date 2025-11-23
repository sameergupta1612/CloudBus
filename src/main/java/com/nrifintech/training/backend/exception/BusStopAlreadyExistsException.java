package com.nrifintech.training.backend.exception;

public class BusStopAlreadyExistsException extends Exception {
    public BusStopAlreadyExistsException() {
        super("Bus stop already exists");
    }
}
