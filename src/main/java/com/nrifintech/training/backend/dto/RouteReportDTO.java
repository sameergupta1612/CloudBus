package com.nrifintech.training.backend.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RouteReportDTO {
    private RouteDTO route;
    private double averageSeatOccupancyPercentage;
    private double totalRevenue;
    private double averageCancellationRate;
}
