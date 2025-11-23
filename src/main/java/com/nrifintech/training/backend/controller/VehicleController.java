package com.nrifintech.training.backend.controller;

import com.nrifintech.training.backend.dto.VehicleDTO;
import com.nrifintech.training.backend.dto.VehicleRequestDTO;
import com.nrifintech.training.backend.exception.VehicleNotFoundException;
import com.nrifintech.training.backend.model.Status;
import com.nrifintech.training.backend.service.VehicleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/vehicle")
@RequiredArgsConstructor
public class VehicleController {
    private final VehicleService vehicleService;

    @GetMapping("/registration-number-exists")
    protected ResponseEntity<Boolean> isRegistrationNumberExists(@RequestParam(name = "registrationNumber") String registrationNumber) {
        return ResponseEntity.ok(vehicleService.registrationNumberExists(registrationNumber));
    }

    @GetMapping("")
    protected ResponseEntity<List<VehicleDTO>> searchVehicles() {
        return ResponseEntity.ok(vehicleService.getAllVehicles());
    }

    @GetMapping("/{registrationNumber}")
    protected ResponseEntity<VehicleDTO> getVehicle(@PathVariable("registrationNumber") String registrationNumber) throws VehicleNotFoundException {
        VehicleDTO vehicleDTO = vehicleService.getVehicleByRegistrationNumber(registrationNumber);
        return ResponseEntity.ok(vehicleDTO);
    }

    @PostMapping("")
    protected ResponseEntity<VehicleDTO> createVehicle(@RequestBody VehicleDTO vehicleDTO) {
        VehicleDTO savedVehicleDTO = vehicleService.createVehicle(vehicleDTO);
        return new ResponseEntity<>(savedVehicleDTO, HttpStatus.CREATED);
    }

    @PutMapping("/{registrationNumber}")
    protected ResponseEntity<VehicleDTO> updateVehicle(@PathVariable("registrationNumber") String registrationNumber, @RequestBody VehicleRequestDTO vehicleRequestDTO) throws VehicleNotFoundException {
        VehicleDTO updatedVehicle = vehicleService.updateVehicle(registrationNumber, vehicleRequestDTO);
        return ResponseEntity.ok(updatedVehicle);
    }

    @GetMapping("/{registrationNumber}/activate")
    protected ResponseEntity<Boolean> activateVehicle(@PathVariable("registrationNumber") String registrationNumber) throws VehicleNotFoundException {
        return ResponseEntity.ok(vehicleService.updateStatus(registrationNumber, Status.ACTIVE));
    }

    @GetMapping("/{registrationNumber}/inactivate")
    protected ResponseEntity<Boolean> inactivateVehicle(@PathVariable("registrationNumber") String registrationNumber) throws VehicleNotFoundException {
        return ResponseEntity.ok(vehicleService.updateStatus(registrationNumber, Status.INACTIVE));
    }
}
