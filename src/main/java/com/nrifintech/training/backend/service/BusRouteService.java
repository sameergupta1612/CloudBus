package com.nrifintech.training.backend.service;

import com.nrifintech.training.backend.exception.BusStopNotAvailableOnRouteException;
import org.springframework.stereotype.Service;

import com.nrifintech.training.backend.repository.BusRouteRepository;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class BusRouteService {
	private final BusRouteRepository busRouteRepository;

	public void checkBusStopAvailability(Long routeId, Long boardingId) throws BusStopNotAvailableOnRouteException {
		if (!busRouteRepository.existsByRouteIdAndBusStopId(routeId, boardingId)) {
			throw new BusStopNotAvailableOnRouteException();
		}
	}

	public int findPositionByRouteIdAndBusStopId(Long routeId, Long busStopId) throws BusStopNotAvailableOnRouteException {
		return busRouteRepository.findPositionByRouteIdAndBusStopId(routeId, busStopId).orElseThrow(BusStopNotAvailableOnRouteException::new);
	}

	public int findPositionBySlotIdAndBusStopId(Long slotId, Long busStopId) throws BusStopNotAvailableOnRouteException {
		return busRouteRepository.findPositionBySlotIdAndBusStopId(slotId, busStopId).orElseThrow(BusStopNotAvailableOnRouteException::new);
	}

	public int countIntermediateBusStops(Long routeId, Long sourceId, Long destinationId) throws BusStopNotAvailableOnRouteException {
		int sourcePosition = busRouteRepository.findPositionByRouteIdAndBusStopId(routeId, sourceId).orElseThrow(BusStopNotAvailableOnRouteException::new);
		int destinationPosition = busRouteRepository.findPositionByRouteIdAndBusStopId(routeId, destinationId).orElseThrow(BusStopNotAvailableOnRouteException::new);
		return Math.abs(destinationPosition - sourcePosition);
	}
}