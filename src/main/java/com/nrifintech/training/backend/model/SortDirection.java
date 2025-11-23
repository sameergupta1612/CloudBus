package com.nrifintech.training.backend.model;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum SortDirection {
    ASC("asc"),
    DESC("desc");

    private final String direction;
}
