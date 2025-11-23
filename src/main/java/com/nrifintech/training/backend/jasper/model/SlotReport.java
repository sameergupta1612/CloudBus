package com.nrifintech.training.backend.jasper.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Time;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SlotReport {
    private Time slotStartTime;
    private Double averageSeatOccupancyPercentage;
    private Double totalRevenue;
    private Double averageCancellationRate;
}
