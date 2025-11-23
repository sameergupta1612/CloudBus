
package com.nrifintech.training.backend.dto;

import com.nrifintech.training.backend.model.Direction;
import com.nrifintech.training.backend.model.Status;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SlotRequestDTO {
    private TimeDTO startTime;
    private Direction direction;
    private String vehicleRegNo;
}
