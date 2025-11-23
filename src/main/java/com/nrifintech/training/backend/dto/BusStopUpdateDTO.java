package com.nrifintech.training.backend.dto;

import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class BusStopUpdateDTO {
    private String name ;
    private String description;
}
