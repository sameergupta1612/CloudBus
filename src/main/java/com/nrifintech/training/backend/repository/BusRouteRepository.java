package com.nrifintech.training.backend.repository;

import com.nrifintech.training.backend.model.BusRoute;
import com.nrifintech.training.backend.model.BusRoutePK;

import java.util.List;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BusRouteRepository extends JpaRepository<BusRoute, BusRoutePK> {
	@Query("select " +
				"(dest.position - src.position) as intermediateStops " +
			"from BusRoute src " +
			"join BusRoute dest " +
				"on src.route.id = dest.route.id " +
				"and src.route.id =: routeId " +
			"where src.busStop.id =: sourceId " +
				"and dest.busStop.id =: destinationId " +
				"and src.route.status = 'ACTIVE'")
	int countIntermediateBusStops(String routeId, String sourceId, String destinationId);

	@Query("select " +
				"r1.route.id " +
			"from BusRoute r1 " +
			"join BusRoute r2 " +
				"on r1.route.id = r2.route.id " +
			"where r1.busStop.id = :boardingId " +
				"and r2.busStop.id=:unboardingId " +
				"and r1.route.status = 'ACTIVE'")
	List<Long> findRouteIdsBySourceAndDestination(
			@Param("boardingId") Long boardingId,
			@Param("unboardingId") Long unboardingId
	);

	@Query("select " +
			"position " +
			"from BusRoute " +
			"where route.id = :routeId " +
				"and busStop.id = :stopId")
	Optional<Integer> findPositionByRouteIdAndBusStopId(
			@Param("routeId") Long routeId,
			@Param("stopId") Long stopId);

	@Query("select " +
				"br.position " +
			"from BusRoute br " +
			"join Slot s " +
			"on s.id=:slotId " +
				"and s.route.id = br.route.id " +
				"and br.busStop.id = :busStopId")
	Optional<Integer> findPositionBySlotIdAndBusStopId(
			@Param("slotId") Long slotId,
			@Param("busStopId") Long busStopId);

	boolean existsByRouteIdAndBusStopId(Long routeId, Long busStopId);
}
