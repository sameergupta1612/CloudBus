package com.nrifintech.training.backend.repository;

import com.nrifintech.training.backend.model.Route;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RouteRepository extends JpaRepository<Route, Long> {

    List<Route> findByNameContainingIgnoreCase(String name);

    boolean existsByName(String name);
}
