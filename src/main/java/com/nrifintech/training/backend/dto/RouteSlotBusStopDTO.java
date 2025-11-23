package com.nrifintech.training.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RouteSlotBusStopDTO {
    private Long id;
    private String name;
    private String sourceId;
    private String destinationId;
    private List<RouteSlotDTO> slots;
    private List<BusStopDTO> busStops;
}
