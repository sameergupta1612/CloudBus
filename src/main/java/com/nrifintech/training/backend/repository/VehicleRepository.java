package com.nrifintech.training.backend.repository;

import com.nrifintech.training.backend.model.Status;
import com.nrifintech.training.backend.model.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle, String> {
    List<Vehicle> findByRegistrationNumberIgnoreCaseAndStatus(String search, Status status);

    Boolean existsByRegistrationNumberIgnoreCase(String registrationNumber);

    List<Vehicle> findAllByOrderByUpdatedAtDesc();
}
