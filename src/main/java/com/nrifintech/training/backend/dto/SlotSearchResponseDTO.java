package com.nrifintech.training.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SlotSearchResponseDTO {
    private Long id;
    private int noOfBusStopsInBetween;
    private double distance;
    private double fare;
    private TimeDTO startTime;
    private TimeDTO endTime;
    private TimeDTO travelTime;
    private VehicleDTO vehicle;
}
