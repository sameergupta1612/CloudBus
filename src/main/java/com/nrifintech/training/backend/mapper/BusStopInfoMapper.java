package com.nrifintech.training.backend.mapper;

import com.nrifintech.training.backend.dto.BusStopInfoDTO;
import com.nrifintech.training.backend.model.BusStop;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {BusStopMapper.class})
public interface BusStopInfoMapper {
    @Mapping(target = "totalRoutes", expression = "java(busStop.getBusRoutes() != null ? busStop.getBusRoutes().size() : 0)")
    @Mapping(target = "totalBuses", expression = "java(busStop.getBusRoutes() != null ? busStop.getBusRoutes().stream().map(busRoute -> busRoute.getRoute().getSlots() != null ? busRoute.getRoute().getSlots().size() : 0).reduce(0, Integer::sum) : 0)")
    @Mapping(target = "totalBoardings", expression = "java(busStop.getSourceBookings() != null ? busStop.getSourceBookings().size() : 0)")
    @Mapping(target = "totalUnboardings", expression = "java(busStop.getDestinationBookings() != null ? busStop.getDestinationBookings().size() : 0)")
    BusStopInfoDTO toDTO(BusStop busStop);
}
