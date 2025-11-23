package com.nrifintech.training.backend.mapper;

import com.nrifintech.training.backend.dto.BusStopDTO;
import com.nrifintech.training.backend.dto.RouteDTO;
import com.nrifintech.training.backend.model.BusRoute;
import com.nrifintech.training.backend.model.Route;
import com.nrifintech.training.backend.model.Status;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", uses = {BusStopMapper.class, SlotMapper.class, TimeMapper.class})
public interface RouteMapper {
    BusStopMapper busStopMapper = Mappers.getMapper(BusStopMapper.class);
    TimeMapper timeMapper = Mappers.getMapper(TimeMapper.class);
    
    @Mapping(target = "busStops", source = "busRoutes", qualifiedByName = "busRoutesToBusStops")
    RouteDTO toDTO(Route route);
    
    @Named("busRoutesToBusStops")
    default List<BusStopDTO> busRoutesToBusStops(List<BusRoute> busRoutes) {
        return busRoutes
                .stream()
                .map(BusRoute::getBusStop)
                .map(busStopMapper::toDTO)
                .toList();
    }
    
    @Mapping(target="id", source="routeDTO.id")
    @Mapping(target="name", source="routeDTO.name")
    @Mapping(target="busRoutes", ignore=true)
    @Mapping(target="slots", ignore=true)
    @Mapping(target="status", ignore=true)
    Route toEntity(RouteDTO routeDTO);

    @Named("mapBusStopsToBusRoutes")
    default List<BusRoute> mapBusStopsToBusRoutes(List<BusStopDTO> busStops) {
        return busStops.stream()
                .map(busStopDTO -> new BusRoute())
                .collect(Collectors.toList());
    }
}
