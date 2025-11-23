package com.nrifintech.training.backend.dto;

import java.time.LocalDate;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookSeatRequestDTO {
	private Long slotId;
	private LocalDate date;
	private int seatCount;
	private Long boardingId;
	private Long unboardingId;
}
