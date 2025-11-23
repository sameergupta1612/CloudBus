package com.nrifintech.training.backend.exception;

public class BusStopNotAvailableOnRouteException extends Exception {
    public BusStopNotAvailableOnRouteException() {
        super("Bus stop not available on route.");
    }
}
