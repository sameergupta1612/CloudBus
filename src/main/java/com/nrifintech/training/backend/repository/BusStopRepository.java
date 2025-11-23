package com.nrifintech.training.backend.repository;

import com.nrifintech.training.backend.model.BusStop;

import java.util.List;

import com.nrifintech.training.backend.model.Status;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BusStopRepository extends JpaRepository<BusStop, Long> {
    boolean existsByName(String name);

    List<BusStop> findByNameContainingIgnoreCaseAndStatus(String search, Status status);

    List<BusStop> findAllByOrderByUpdatedAtDesc();
}
