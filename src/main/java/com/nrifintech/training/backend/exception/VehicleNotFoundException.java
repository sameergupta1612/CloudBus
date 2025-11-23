package com.nrifintech.training.backend.exception;

public class VehicleNotFoundException extends Exception {
    public VehicleNotFoundException() {
        super("Vehicle not found");
    }
}
