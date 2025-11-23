package com.nrifintech.training.backend.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.nrifintech.training.backend.model.Status;
import com.nrifintech.training.backend.model.VehicleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleDTO {
	private String registrationNumber;
	private int capacity;
	private boolean ac;
	private boolean wifi;
	private VehicleType type;
	private double farePerKm;
	private Status status;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern ="yyyy-MM-dd'T'HH:mm:ss.SSSZZ", locale = "en_IN", timezone = "Asia/Kolkata")
	private Instant createdAt;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern ="yyyy-MM-dd'T'HH:mm:ss.SSSZZ", without = JsonFormat.Feature.WRITE_DATE_TIMESTAMPS_AS_NANOSECONDS, locale = "en_IN", timezone = "Asia/Kolkata")
	private Instant updatedAt;
}
