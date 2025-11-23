package com.nrifintech.training.backend.mapper;

import org.mapstruct.Mapper;

import com.nrifintech.training.backend.dto.TicketDTO;
import com.nrifintech.training.backend.model.Booking;
import org.mapstruct.Mapping;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Mapper(componentModel = "spring", uses = {BusStopMapper.class, VehicleMapper.class})
public interface TicketMapper {
	@Mapping(target = "vehicle", source = "slot.vehicle")
	@Mapping(target = "cancellationWindowCloses", expression = "java(calculateCancellationWindowCloses(booking))")
	TicketDTO toDTO(Booking booking);

	default LocalDateTime calculateCancellationWindowCloses(Booking booking) {
		LocalTime slotTime = LocalTime.of(booking.getSlot().getStartTime().getHour(), booking.getSlot().getStartTime().getMinute());
		LocalDateTime slotDateTime = LocalDateTime.of(booking.getTripDate(), slotTime);
		return slotDateTime.minusMinutes(30);
	}
}
