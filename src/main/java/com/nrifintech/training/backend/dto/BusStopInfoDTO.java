package com.nrifintech.training.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BusStopInfoDTO {
    private BusStopDTO busStop;
    private int totalRoutes;
    private int totalBuses;
    private int totalBoardings;
    private int totalUnboardings;
}
