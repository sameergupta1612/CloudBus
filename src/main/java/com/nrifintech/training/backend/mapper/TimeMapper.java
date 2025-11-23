package com.nrifintech.training.backend.mapper;

import org.mapstruct.Mapper;

import com.nrifintech.training.backend.dto.TimeDTO;
import com.nrifintech.training.backend.model.Time;

@Mapper(componentModel = "spring")
public interface TimeMapper {
	TimeDTO toDTO(Time time);
}
