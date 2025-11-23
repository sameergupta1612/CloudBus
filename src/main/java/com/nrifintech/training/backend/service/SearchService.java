package com.nrifintech.training.backend.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import com.nrifintech.training.backend.dto.*;
import com.nrifintech.training.backend.exception.BusStopNotAvailableOnRouteException;
import com.nrifintech.training.backend.exception.BusStopNotFoundException;
import com.nrifintech.training.backend.exception.InvalidBoardingUnboardingException;
import com.nrifintech.training.backend.exception.RouteNotFoundException;
import com.nrifintech.training.backend.model.Direction;
import com.nrifintech.training.backend.model.Status;
import com.nrifintech.training.backend.util.RouteUtils;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SearchService {
    private final RouteUtils routeUtils;
    private final BusStopService busStopService;
    private final RouteService routeService;
    private final BusRouteService busRouteService;
    private final VehicleService vehicleService;

    public List<BusStopDTO> searchBusStops(String search) {
        return busStopService.searchBusStops(search);
    }

    public RouteSlotSearchResponseDTO searchRouteSlotBySourceAndDestination(Long boardingId, Long unboardingId) throws BusStopNotFoundException, RouteNotFoundException, BusStopNotAvailableOnRouteException, InvalidBoardingUnboardingException {
        if (boardingId.equals(unboardingId)) {
            throw new InvalidBoardingUnboardingException();
        }
        BusStopDTO boarding = busStopService.getBusStopById(boardingId);
        BusStopDTO unboarding = busStopService.getBusStopById(unboardingId);

        List<Long> routeIds = routeService.getRouteIdsBySourceAndDestination(boardingId, unboardingId);

        List<RouteSearchResponseDTO> routes = new ArrayList<>();

        for (Long routeId : routeIds) {

            RouteDTO route = routeService.findByRouteId(routeId);

            int routeStartPosition = busRouteService.findPositionByRouteIdAndBusStopId(routeId, boardingId);
            int routeStopPosition = busRouteService.findPositionByRouteIdAndBusStopId(routeId, unboardingId);
            int startPosition = routeStartPosition;
            int stopPosition = routeStopPosition;
            if (stopPosition < startPosition) {
                startPosition = route.getBusStops().size() - startPosition - 1;
                stopPosition = route.getBusStops().size() - stopPosition - 1;
            }
            int noOfBusStopsInBetween = stopPosition - startPosition;

            double distance = routeUtils.calculateDistance(noOfBusStopsInBetween);
            double timeInHoursToBoard = routeUtils.calculateTimeInHours(startPosition);
            double timeInHoursToUnboard = routeUtils.calculateTimeInHours(stopPosition);
            double travelTimeInHours = routeUtils.calculateTimeInHours(noOfBusStopsInBetween);

            RouteSearchResponseDTO routeSearchResponseDTO = RouteSearchResponseDTO
                    .builder()
                    .id(route.getId())
                    .name(route.getName())
                    .slots(
                            route
                                    .getSlots()
                                    .stream()
                                    .filter(slot ->
                                            routeStartPosition < routeStopPosition
                                                    ? slot.getDirection().equals(Direction.UP)
                                                    : slot.getDirection().equals(Direction.DOWN)
                                    )
                                    .filter(
                                            slot -> slot.getStatus().equals(Status.ACTIVE)
                                    )
                                    .map(
                                            slot -> SlotSearchResponseDTO
                                                    .builder()
                                                    .id(slot.getId())
                                                    .noOfBusStopsInBetween(noOfBusStopsInBetween)
                                                    .distance(distance)
                                                    .fare(routeUtils.calculateFare(noOfBusStopsInBetween, slot.getVehicle().getFarePerKm()))
                                                    .startTime(routeUtils.addHours(slot.getStartTime(), timeInHoursToBoard))
                                                    .endTime(routeUtils.addHours(slot.getStartTime(), timeInHoursToUnboard))
                                                    .travelTime(routeUtils.getTime(travelTimeInHours))
                                                    .vehicle(slot.getVehicle())
                                                    .build()
                                    )
                                    .toList()
                    )
                    .busStops(route.getBusStops())
                    .build();

            if (routeStartPosition > routeStopPosition) {
                List<BusStopDTO> busStops = new ArrayList<>(routeSearchResponseDTO.getBusStops());
                Collections.reverse(busStops);
                routeSearchResponseDTO.setBusStops(busStops);
            }

            routes.add(routeSearchResponseDTO);
        }

        return RouteSlotSearchResponseDTO
                .builder()
                .boarding(boarding)
                .unboarding(unboarding)
                .routes(routes)
                .build();
    }

    public List<RouteDTO> searchRoutes(String search) {
        return routeService.searchRoutes(search);
    }

    public List<VehicleDTO> searchVehicles(String search) {
        return vehicleService.searchVehicles(search);
    }
}
