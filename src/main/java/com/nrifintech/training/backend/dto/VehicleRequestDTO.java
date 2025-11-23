package com.nrifintech.training.backend.dto;

import com.nrifintech.training.backend.model.VehicleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleRequestDTO {
    private int capacity;
    private boolean ac;
    private boolean wifi;
    private VehicleType type;
    private double farePerKm;
}
