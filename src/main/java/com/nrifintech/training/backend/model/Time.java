package com.nrifintech.training.backend.model;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Range;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class Time {
    @Range(min = 0, max = 23, message = "Hour should be between 0 and 23")
    private int hour;
    @Range(min = 0, max = 59, message = "Minute should be between 0 and 59")
    private int minute;
}