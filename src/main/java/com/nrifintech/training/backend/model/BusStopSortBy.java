package com.nrifintech.training.backend.model;

import lombok.Data;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum BusStopSortBy {
    ID("id"),
    NAME("name"),
    TOTAL_ROUTES("totalRoutes"),
    TOTAL_BUSES("totalBuses"),
    TOTAL_BOARDINGS("totalBoardings"),
    TOTAL_UNBOARDINGS("totalUnboardings"),
    CREATED_AT("createdAt"),
    UPDATED_AT("updatedAt");

    private final String sortBy;
}
