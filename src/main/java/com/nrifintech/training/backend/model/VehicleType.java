package com.nrifintech.training.backend.model;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum VehicleType {
    ECONOMY("ECONOMY"),
    DELUXE("DELUXE"),
    SLEEPER("SLEEPER");

    private final String value;
}
