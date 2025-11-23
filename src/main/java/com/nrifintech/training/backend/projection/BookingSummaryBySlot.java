package com.nrifintech.training.backend.projection;

import com.nrifintech.training.backend.model.Route;
import com.nrifintech.training.backend.model.Slot;

public interface BookingSummaryBySlot {
    Long getRouteId();
    Long getSlotId();
    //Average Seat Count for the trips in the given date range
    double getAverageSeatOccupancyPercentage();
    //Total Revenue for the trips in the given date range
    double getTotalRevenue();
    //Average Cancellation Rate for the trips in the given date range
    double getAverageCancellationRate();
}
