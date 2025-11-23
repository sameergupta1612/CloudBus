package com.nrifintech.training.backend.model;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum MailType {
    CONFIRMATION("CONFIRMATION"),
    CANCELLATION("CANCELLATION");

    private final String type;
}