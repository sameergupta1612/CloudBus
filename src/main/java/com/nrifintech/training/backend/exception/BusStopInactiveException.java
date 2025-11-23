package com.nrifintech.training.backend.exception;

public class BusStopInactiveException extends Exception {
    public BusStopInactiveException() {
        super("Bus stop is inactive");
    }
}
