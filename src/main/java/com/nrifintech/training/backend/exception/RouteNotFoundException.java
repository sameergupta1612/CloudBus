package com.nrifintech.training.backend.exception;

public class RouteNotFoundException extends Exception {
    public RouteNotFoundException() {
        super("Route not found");
    }
}
