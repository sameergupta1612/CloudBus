package com.nrifintech.training.backend.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Permission {
    GENERATE_REPORT("report:generate");
    private final String permission;
}