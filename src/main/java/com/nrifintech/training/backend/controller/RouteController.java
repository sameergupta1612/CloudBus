package com.nrifintech.training.backend.controller;

import com.nrifintech.training.backend.dto.RouteDTO;
import com.nrifintech.training.backend.exception.RouteNotFoundException;
import com.nrifintech.training.backend.model.Status;
import com.nrifintech.training.backend.service.RouteService;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/route")
@RequiredArgsConstructor
public class RouteController {
    private final RouteService routeService;

    @GetMapping("/name-exists")
    protected ResponseEntity<Boolean> isRouteNameExists(@RequestParam(name = "name") String name) {
        return ResponseEntity.ok(routeService.nameExists(name));
    }

    @GetMapping("")
    protected ResponseEntity<List<RouteDTO>> getAllRoutes() {
        return ResponseEntity.ok(routeService.findAllRoutes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RouteDTO> getRouteById(@PathVariable("id") Long id) throws RouteNotFoundException{
        return ResponseEntity.ok(routeService.findByRouteId(id));
    }

    @PostMapping("")
    protected ResponseEntity<RouteDTO> createRoute(@RequestBody RouteDTO routeDTO) {
        RouteDTO createdRoute = routeService.createRoute(routeDTO);
        return ResponseEntity.ok(createdRoute);
    }

    @PutMapping("/{id}")
    protected ResponseEntity<RouteDTO> updateRoute(@PathVariable("id") Long id, @RequestBody RouteDTO routeDTO) throws RouteNotFoundException {
        RouteDTO updatedRoute = routeService.updateRoute(id, routeDTO);
        return ResponseEntity.ok(updatedRoute);
    }

    @GetMapping("/{id}/activate")
    protected ResponseEntity<Boolean> enableRoute(@PathVariable("id") Long id)  throws RouteNotFoundException {
    	return ResponseEntity.ok(routeService.updateStatus(id, Status.ACTIVE));
    }

    @GetMapping("/{id}/inactivate")
    protected ResponseEntity<Boolean> disableRoute(@PathVariable("id") Long id)  throws RouteNotFoundException {
    	routeService.updateStatus(id, Status.INACTIVE);
    	return ResponseEntity.ok(routeService.updateStatus(id, Status.INACTIVE));
    }
}
