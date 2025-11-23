package com.nrifintech.training.backend.service;

import com.nrifintech.training.backend.dto.VehicleDTO;
import com.nrifintech.training.backend.dto.VehicleRequestDTO;
import com.nrifintech.training.backend.exception.SlotNotFoundException;
import com.nrifintech.training.backend.exception.VehicleNotFoundException;
import com.nrifintech.training.backend.mapper.VehicleMapper;
import com.nrifintech.training.backend.model.AC;
import com.nrifintech.training.backend.model.Status;
import com.nrifintech.training.backend.model.Vehicle;
import com.nrifintech.training.backend.model.Wifi;
import com.nrifintech.training.backend.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VehicleService {
    private final VehicleRepository vehicleRepository;
    private final VehicleMapper vehicleMapper;
    private final SlotService slotService;

    public List<VehicleDTO> searchVehicles(String search) {
        List<Vehicle> vehicles = vehicleRepository.findByRegistrationNumberIgnoreCaseAndStatus(search, Status.ACTIVE);
        return vehicles.stream()
                .map(vehicleMapper::toDTO)
                .toList();
    }

    public List<VehicleDTO> getAllVehicles() {
        List<Vehicle> vehicles = vehicleRepository.findAllByOrderByUpdatedAtDesc();
        return vehicles.stream()
                .map(vehicleMapper::toDTO)
                .toList();
    }

    public VehicleDTO getVehicleByRegistrationNumber(String registrationNumber) throws VehicleNotFoundException {
        return vehicleMapper.toDTO(
                vehicleRepository.
                        findById(registrationNumber).
                        orElseThrow(VehicleNotFoundException::new)
        );
    }

    public VehicleDTO createVehicle(VehicleDTO vehicleDTO) {

        Vehicle vehicle = Vehicle.builder()
                .registrationNumber(vehicleDTO.getRegistrationNumber())
                .capacity(vehicleDTO.getCapacity())
                .ac(vehicleDTO.isAc()? AC.YES : AC.NO)
                .wifi(vehicleDTO.isWifi()? Wifi.YES : Wifi.NO)
                .type(vehicleDTO.getType())
                .farePerKm(vehicleDTO.getFarePerKm())
                .build();

        return vehicleMapper.toDTO(vehicleRepository.save(vehicle));

    }

    public VehicleDTO updateVehicle(String registrationNumber, VehicleRequestDTO vehicleRequestDTO) throws VehicleNotFoundException {

        Vehicle vehicle = vehicleRepository.findById(registrationNumber).orElseThrow(VehicleNotFoundException::new);

        vehicle.setCapacity(vehicleRequestDTO.getCapacity());
        vehicle.setAc(vehicleRequestDTO.isAc()? AC.YES : AC.NO);
        vehicle.setWifi(vehicleRequestDTO.isWifi()? Wifi.YES : Wifi.NO);
        vehicle.setType(vehicleRequestDTO.getType());
        vehicle.setFarePerKm(vehicleRequestDTO.getFarePerKm());

        return vehicleMapper.toDTO(vehicleRepository.save(vehicle));
    }

    public boolean updateStatus(String registrationNumber, Status status) throws VehicleNotFoundException {
        Vehicle vehicle = vehicleRepository.findById(registrationNumber).orElseThrow(VehicleNotFoundException::new);
        if (status.equals(vehicle.getStatus())) {
            return false;
        }
        vehicle.setStatus(status);
        vehicleRepository.save(vehicle);
        statusChangeEffect(registrationNumber);
        return true;
    }

    public Boolean registrationNumberExists(String registrationNumber) {
        return vehicleRepository.existsByRegistrationNumberIgnoreCase(registrationNumber);
    }

    @Async
    public void statusChangeEffect(String registrationNumber) throws VehicleNotFoundException {
        Vehicle vehicle = vehicleRepository.findById(registrationNumber).orElseThrow(VehicleNotFoundException::new);
        if (vehicle.getStatus().equals(Status.INACTIVE)) {
            vehicle.getSlots().forEach(slot -> {
                slot.setStatus(Status.INACTIVE);
                slotService.statusChangeEffect(slot.getId());
            });
            vehicleRepository.save(vehicle);
        }
    }
}
