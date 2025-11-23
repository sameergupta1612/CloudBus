package com.nrifintech.training.backend.controller;

import com.nrifintech.training.backend.model.*;
import com.nrifintech.training.backend.service.TestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.*;

@Controller
@RequestMapping(path = "/api/v1/test")
@Tag(name = "Test Controller", description = "Test controller")
@SecurityRequirement(name = "BearerAuth")
@RequiredArgsConstructor
public class TestController {
    private final TestService testService;

    @Operation(
            summary = "Test",
            description = "Test endpoint",
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Test successful"),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden")
            }
    )
    @GetMapping
    protected ResponseEntity<String> test() {
        List<String> busStopNames = List.of(
                "Esplanade Junction",
                "Gariahat Crossing",
                "Howrah Bridge Terminal",
                "Park Street Metro Station",
                "Salt Lake Sector V Bus Stop",
                "Tollygunge Phari",
                "Kalighat Temple Bus Stop",
                "Ballygunge Station Road",
                "Behala Chowrasta",
                "Ruby Hospital Bus Stop",
                "Jadavpur University Gate",
                "Dhakuria Bridge",
                "Shyambazar Five Point Crossing",
                "Ultadanga Hudco",
                "Science City Bus Terminus",
                "Jodhpur Park Bus Stop",
                "Airport Gate No. 1",
                "Dakshineswar Temple Junction",
                "Lake Town Bus Depot",
                "Naktala Bus Stand"
        );
        List<BusStop> busStops = testService.addBusStops(busStopNames);
        List<String> routeNames = List.of(
                "Esplanade - Howrah Bridge",
                "Gariahat - Salt Lake Sector V",
                "Tollygunge - Kalighat Temple",
                "Ballygunge - Behala Chowrasta",
                "Ruby Hospital - Jadavpur University",
                "Dhakuria - Shyambazar",
                "Ultadanga - Science City",
                "Jodhpur Park - Airport",
                "Dakshineswar - Lake Town",
                "Naktala - Airport"
        );
        List<Route> routes = testService.addRoutes(routeNames);
        int[][] routesArray = {
                { 1, 3, 5, 8, 9, 12, 14, 17 },
                { 2, 4, 5, 7, 11, 13, 15, 18 },
                { 6, 8, 10, 12, 14, 16, 19, 20 },
                { 1, 2, 4, 6, 9, 11, 13, 15 },
                { 3, 5, 7, 10, 12, 14, 16, 18 },
                { 2, 3, 6, 8, 9, 12, 15, 20 }
        };
        List<List<BusRoute>> busRoutes = new ArrayList<>();
        for (int i = 0; i < routesArray.length; i++) {
            Route route = routes.get(i);
            List<BusStop> routeBusStops = new ArrayList<>();
            for (int j = 0; j < routesArray[i].length; j++) {
                routeBusStops.add(busStops.get(routesArray[i][j] - 1));
            }
            List<BusRoute> busRoute = testService.addBusRoute(route, routeBusStops);
            busRoutes.add(busRoute);
        }
        List<String[]> vehicleData = new ArrayList<>();
        vehicleData.add(new String[]{"WB128252", "12"});
        vehicleData.add(new String[]{"WB284856", "16"});
        vehicleData.add(new String[]{"WB392764", "8"});
        vehicleData.add(new String[]{"WB461938", "10"});
        vehicleData.add(new String[]{"WB573829", "14"});
        List<Vehicle> vehicles = testService.addVehicles(vehicleData);
        List<String[]> slotData = new ArrayList<>();
        slotData.add(new String[]{"1", "08:00", "0"});
        slotData.add(new String[]{"1", "10:30", "1"});
        slotData.add(new String[]{"1", "14:15", "2"});
        slotData.add(new String[]{"1", "17:45", "3"});
        slotData.add(new String[]{"2", "08:30", "0"});
        slotData.add(new String[]{"2", "12:15", "1"});
        slotData.add(new String[]{"2", "15:00", "2"});
        slotData.add(new String[]{"2", "18:30", "3"});
        slotData.add(new String[]{"3", "09:00", "0"});
        slotData.add(new String[]{"3", "13:00", "1"});
        slotData.add(new String[]{"3", "16:45", "2"});
        slotData.add(new String[]{"3", "20:00", "3"});
        slotData.add(new String[]{"4", "07:45", "0"});
        slotData.add(new String[]{"4", "11:00", "1"});
        slotData.add(new String[]{"4", "14:45", "2"});
        slotData.add(new String[]{"5", "09:30", "0"});
        slotData.add(new String[]{"5", "13:30", "1"});
        slotData.add(new String[]{"5", "17:15", "2"});
        slotData.add(new String[]{"6", "10:00", "0"});
        slotData.add(new String[]{"6", "14:00", "1"});
        slotData.add(new String[]{"6", "17:45", "2"});
        slotData.add(new String[]{"6", "21:00", "3"});
        List<Slot> slots = new ArrayList<>();
        for (String[] data : slotData) {
            slots.add(testService.addSlot(routes, vehicles, data));
        }
        System.out.println(busStops);
        System.out.println(routes);
        System.out.println(busRoutes);
        System.out.println(vehicles);
        System.out.println(slots);
        return ResponseEntity.ok("User Test Successful");
    }
}
