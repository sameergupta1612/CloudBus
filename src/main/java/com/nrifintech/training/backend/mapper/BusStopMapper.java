package com.nrifintech.training.backend.mapper;

import org.mapstruct.Mapper;

import com.nrifintech.training.backend.dto.BusStopDTO;
import com.nrifintech.training.backend.model.BusStop;

@Mapper(componentModel = "spring")
public interface BusStopMapper {
    BusStopDTO toDTO(BusStop busStop);
}
