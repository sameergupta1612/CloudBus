package com.nrifintech.training.backend.controller;

import java.util.List;

import com.nrifintech.training.backend.dto.RouteDTO;
import com.nrifintech.training.backend.dto.RouteSlotSearchResponseDTO;
import com.nrifintech.training.backend.dto.VehicleDTO;
import com.nrifintech.training.backend.exception.BusStopNotAvailableOnRouteException;
import com.nrifintech.training.backend.exception.BusStopNotFoundException;
import com.nrifintech.training.backend.exception.InvalidBoardingUnboardingException;
import com.nrifintech.training.backend.exception.RouteNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.nrifintech.training.backend.dto.BusStopDTO;
import com.nrifintech.training.backend.service.SearchService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class SearchController {
    private final SearchService searchService;

    @GetMapping("/bus-stop")
    protected ResponseEntity<List<BusStopDTO>> searchBusStops(@RequestParam(value = "search") String search) {
        return ResponseEntity.ok(searchService.searchBusStops(search));
    }

    @GetMapping("/route-slot")
    protected ResponseEntity<RouteSlotSearchResponseDTO> searchRoutes(
            @RequestParam(value = "sourceId") Long sourceId,
            @RequestParam(value = "destinationId") Long destinationId
    ) throws BusStopNotFoundException, BusStopNotAvailableOnRouteException, RouteNotFoundException, InvalidBoardingUnboardingException {
        return ResponseEntity.ok(searchService.searchRouteSlotBySourceAndDestination(sourceId, destinationId));
    }

    @GetMapping("/route")
    protected ResponseEntity<List<RouteDTO>> searchRoutes(
            @RequestParam(value = "search") String search
    ) {
        return ResponseEntity.ok(searchService.searchRoutes(search));
    }

    @GetMapping("/vehicle")
    protected ResponseEntity<List<VehicleDTO>> searchVehicles(
            @RequestParam(value = "search") String search
    ) {
        return ResponseEntity.ok(searchService.searchVehicles(search));
    }
}
