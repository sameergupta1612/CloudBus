package com.nrifintech.training.backend.service;

import com.nrifintech.training.backend.dto.RouteDTO;
import com.nrifintech.training.backend.exception.RouteNotFoundException;
import com.nrifintech.training.backend.mapper.RouteMapper;
import com.nrifintech.training.backend.model.Route;
import com.nrifintech.training.backend.model.Status;
import com.nrifintech.training.backend.repository.BusRouteRepository;
import com.nrifintech.training.backend.repository.RouteRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RouteService  {
    private final RouteRepository routeRepository;
    private final BusRouteRepository busRouteRepository ;
    private final RouteMapper routeMapper;

    public boolean nameExists(String name) {
        return routeRepository.existsByName(name);
    }

    public List<Long> getRouteIdsBySourceAndDestination(Long boardingId, Long unboardingId) {
        return busRouteRepository.findRouteIdsBySourceAndDestination(boardingId, unboardingId);
    }

    public RouteDTO findByRouteId(Long routeId) throws RouteNotFoundException {
        Route route = routeRepository.findById(routeId).orElseThrow(RouteNotFoundException::new);
        return routeMapper.toDTO(route);
    }

    public RouteDTO createRoute(RouteDTO routeDTO) {
        Route route = routeMapper.toEntity(routeDTO);
        return routeMapper.toDTO(routeRepository.save(route));
    }

    public RouteDTO updateRoute(Long routeId, RouteDTO routeDTO) throws RouteNotFoundException {
        Route existingRoute = routeRepository.findById(routeId).orElseThrow(RouteNotFoundException::new);
        existingRoute.setName(routeDTO.getName());
        return routeMapper.toDTO(routeRepository.save(existingRoute));
    }

    public List<RouteDTO> findAllRoutes() {
        List<Route> routes = routeRepository.findAll();
        return routes.stream()
                     .map(routeMapper::toDTO)
                     .collect(Collectors.toList());
    }

    public boolean updateStatus(Long id, Status status) throws RouteNotFoundException {
    	Route route = routeRepository.findById(id).orElseThrow(RouteNotFoundException::new);
        if (route.getStatus().equals(status)) {
            return false;
        }
    	route.setStatus(status);
    	routeRepository.save(route);
        return true;
    }

	public List<RouteDTO> searchRoutes(String name) {
		List<Route> existingRoute = routeRepository.findByNameContainingIgnoreCase(name);
		return existingRoute.stream().map(routeMapper::toDTO).toList();
	}
}
