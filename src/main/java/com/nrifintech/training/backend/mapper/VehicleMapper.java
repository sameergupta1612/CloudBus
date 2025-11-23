package com.nrifintech.training.backend.mapper;

import org.mapstruct.Mapper;

import com.nrifintech.training.backend.dto.VehicleDTO;
import com.nrifintech.training.backend.model.Vehicle;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface VehicleMapper {
	@Mapping(target = "ac", expression = "java(vehicle.getAc().equals(com.nrifintech.training.backend.model.AC.YES))")
	@Mapping(target = "wifi", expression = "java(vehicle.getWifi().equals(com.nrifintech.training.backend.model.Wifi.YES))")
	VehicleDTO toDTO(Vehicle vehicle);
}
