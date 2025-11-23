package com.nrifintech.training.backend.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.nrifintech.training.backend.model.Direction;
import com.nrifintech.training.backend.model.Status;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SlotDTO {
    private Long id;
    private TimeDTO startTime;
    private Direction direction;
    private Status status;
    private VehicleDTO vehicle;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern ="yyyy-MM-dd'T'HH:mm:ss.SSSZZ", locale = "en_IN", timezone = "Asia/Kolkata")
    private Instant createdAt;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern ="yyyy-MM-dd'T'HH:mm:ss.SSSZZ", without = JsonFormat.Feature.WRITE_DATE_TIMESTAMPS_AS_NANOSECONDS, locale = "en_IN", timezone = "Asia/Kolkata")
    private Instant updatedAt;
}
