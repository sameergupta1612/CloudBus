package com.nrifintech.training.backend.controller;

import com.nrifintech.training.backend.dto.BusStopInfoDTO;
import com.nrifintech.training.backend.exception.*;

import com.nrifintech.training.backend.model.Status;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.nrifintech.training.backend.service.BusStopService;

import lombok.RequiredArgsConstructor;

import com.nrifintech.training.backend.dto.BusStopRequestDTO;
import com.nrifintech.training.backend.dto.BusStopUpdateDTO;

import java.util.List;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/v1/bus-stop")
@RequiredArgsConstructor
public class BusStopController {
    private final BusStopService busStopService;

    @GetMapping("/name-exists")
    protected ResponseEntity<Boolean> isBusStopNameExists(@RequestParam(name = "name") String name) {
        return ResponseEntity.ok(busStopService.nameExists(name));
    }

    @GetMapping("")
    protected ResponseEntity<List<BusStopInfoDTO>> getAllBusStops() {
        return ResponseEntity.ok(busStopService.getAllBusStops());
    }

    @GetMapping("/{id}")
    protected ResponseEntity<BusStopInfoDTO> getBusStopById(
            @PathVariable Long id
    ) throws BusStopNotFoundException {
        return ResponseEntity.ok(busStopService.getBusStopInfoById(id));
    }

    @PostMapping("")
    protected ResponseEntity<BusStopInfoDTO> addBusStop(
            @RequestBody BusStopRequestDTO busStopRequestDTO
    ) throws BusStopAlreadyExistsException {
        return ResponseEntity.ok(busStopService.addBusStop(busStopRequestDTO));
    }

    @PutMapping("/{id}")
    protected ResponseEntity<BusStopInfoDTO> updateBusStop(
            @PathVariable Long id,
            @RequestBody BusStopUpdateDTO busStopUpdateDTO
    ) throws BusStopNotFoundException, BusStopAlreadyExistsException {
        return ResponseEntity.ok(busStopService.updateBusStop(id, busStopUpdateDTO));
    }

    @GetMapping("/{id}/activate")
    protected ResponseEntity<Boolean> activateBusStop(@PathVariable Long id) throws BusStopNotFoundException {
        return ResponseEntity.ok(busStopService.updateStatus(id, Status.ACTIVE));
    }

    @GetMapping("/{id}/inactivate")
    protected ResponseEntity<Boolean> deactivateBusStop(@PathVariable Long id) throws BusStopNotFoundException {
        return ResponseEntity.ok(busStopService.updateStatus(id, Status.INACTIVE));
    }
}
