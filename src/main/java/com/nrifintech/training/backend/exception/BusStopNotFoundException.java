package com.nrifintech.training.backend.exception;

public class BusStopNotFoundException extends Exception {
	public BusStopNotFoundException() {
        super("Bus stop not found");
    }
}
