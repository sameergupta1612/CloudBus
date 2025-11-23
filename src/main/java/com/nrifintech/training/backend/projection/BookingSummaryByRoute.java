package com.nrifintech.training.backend.projection;

import com.nrifintech.training.backend.model.Route;

public interface BookingSummaryByRoute {
    Long getRouteId();
    //Average Seat Count for the trips in the given date range
    double getAverageSeatOccupancyPercentage();
    //Total Revenue for the trips in the given date range
    double getTotalRevenue();
    //Average Cancellation Rate for the trips in the given date range
    double getAverageCancellationRate();
}
