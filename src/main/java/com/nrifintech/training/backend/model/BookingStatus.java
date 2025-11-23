package com.nrifintech.training.backend.model;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum BookingStatus {
    BOOKED("BOOKED"),
    CANCELLED("CANCELLED");

    private final String status;
}