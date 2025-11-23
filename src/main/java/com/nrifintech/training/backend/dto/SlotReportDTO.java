package com.nrifintech.training.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SlotReportDTO {
    private SlotDTO slot;
    private double averageSeatOccupancyPercentage;
    private double totalRevenue;
    private double averageCancellationRate;
}
