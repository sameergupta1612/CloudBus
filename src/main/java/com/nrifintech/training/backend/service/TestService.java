package com.nrifintech.training.backend.service;

import com.nrifintech.training.backend.model.*;
import com.nrifintech.training.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TestService {
    private final BusStopRepository busStopRepository;
    private final RouteRepository routeRepository;
    private final BusRouteRepository busRouteRepository;
    private final VehicleRepository vehicleRepository;
    private final SlotRepository slotRepository;

    public List<BusStop> addBusStops(List<String> busStopNames) {
        List<BusStop> busStops = busStopNames
                .stream()
                .map(busStopName -> BusStop
                        .builder()
                        .name(busStopName)
                        .status(Status.ACTIVE)
                        .build()
                )
                .toList();
        busStopRepository.saveAll(busStops);
        return busStops;
    }

    public List<Route> addRoutes(List<String> routeNames) {
        List<Route> routes = routeNames
                .stream()
                .map(routeName -> Route
                        .builder()
                        .name(routeName)
                        .build()
                )
                .toList();
        routeRepository.saveAll(routes);
        return routes;
    }

    public List<BusRoute> addBusRoute(Route route, List<BusStop> busStops) {
        List<BusRoute> busRoutes = new ArrayList<>();
//        List<BusRoute> busRoutes = busStops
//                .stream()
//                .map(busStop -> BusRoute
//                        .builder()
//                        .route(route)
//                        .busStop(busStop)
//                        .build()
//                )
//                .collect(Collectors.toList());
        for (int i = 0; i < busStops.size(); i++) {
            BusRoutePK busRoutePK = BusRoutePK
                    .builder()
                    .routeId(route.getId())
                    .busStopId(busStops.get(i).getId())
                    .build();
            BusRoute busRoute = BusRoute
                    .builder()
                    .id(busRoutePK)
                    .route(route)
                    .busStop(busStops.get(i))
                    .position(i)
                    .build();
            busRoutes.add(busRoute);
        }
        System.out.println(busRoutes);
        busRouteRepository.saveAll(busRoutes);
        return busRoutes;
    }

    public List<Vehicle> addVehicles(List<String[]> vehicleData) {
        List<Vehicle> vehicles = new ArrayList<>();
        for (String[] data : vehicleData) {
            VehicleType type = Math.random() < 0.3 ? VehicleType.ECONOMY : Math.random() < 0.6 ? VehicleType.DELUXE : VehicleType.SLEEPER;
            Vehicle vehicle = Vehicle
                    .builder()
                    .registrationNumber(data[0])
                    .capacity(Integer.parseInt(data[1]))
                    .ac(Math.random() > 0.5 ? AC.YES : AC.NO)
                    .wifi(Math.random() > 0.5 ? Wifi.YES : Wifi.NO)
                    .type(type)
                    .farePerKm(type == VehicleType.ECONOMY ? 10 : type == VehicleType.DELUXE ? 15 : 20)
                    .build();
            vehicles.add(vehicle);
        }
        vehicleRepository.saveAll(vehicles);
        return vehicles;
    }

    public Slot addSlot(List<Route> routes, List<Vehicle> vehicles, String[] data) {
        Time startTime = Time
                .builder()
                .hour(Integer.parseInt(data[1].split(":")[0]))
                .minute(Integer.parseInt(data[1].split(":")[1]))
                .build();
        Slot slot = Slot
                .builder()
                .startTime(startTime)
                .route(routes.get(Integer.parseInt(data[0]) - 1))
                .vehicle(vehicles.get(Integer.parseInt(data[2])))
                .direction(Math.random() > 0.5 ? Direction.UP : Direction.DOWN)
                .status(Status.ACTIVE)
                .build();
        slotRepository.save(slot);
        return slot;
    }
}
