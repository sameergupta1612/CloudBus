package com.nrifintech.training.backend.controller;

import com.nrifintech.training.backend.dto.SlotDTO;
import com.nrifintech.training.backend.dto.SlotRequestDTO;
import com.nrifintech.training.backend.exception.RouteNotFoundException;
import com.nrifintech.training.backend.exception.SlotNotFoundException;
import com.nrifintech.training.backend.exception.VehicleNotFoundException;
import com.nrifintech.training.backend.model.Status;
import com.nrifintech.training.backend.service.SlotService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/slot")
@RequiredArgsConstructor
public class SlotController {
    private final SlotService slotService;

    @GetMapping("")
    protected ResponseEntity<List<SlotDTO>> getAllSlots() {
        return ResponseEntity.ok(slotService.getAllSlots());
    }

    @GetMapping("/{id}")
    protected ResponseEntity<SlotDTO> getSlotById(@PathVariable(name = "id") Long id) throws SlotNotFoundException {
        return ResponseEntity.ok(slotService.getSlotById(id));
    }

    @PostMapping("/{routeId}")
    protected ResponseEntity<SlotDTO> createSlot(@PathVariable(name = "routeId") Long routeId, @RequestBody SlotRequestDTO slotRequestDTO) throws VehicleNotFoundException, RouteNotFoundException {
        return ResponseEntity.ok(slotService.createSlot(routeId, slotRequestDTO));
    }

    @PutMapping("/{id}")
    protected ResponseEntity<SlotDTO> updateSlot(@PathVariable("id") Long id, @RequestBody SlotRequestDTO slotRequestDTO) throws SlotNotFoundException, VehicleNotFoundException {
        return ResponseEntity.ok(slotService.updateSlot(id, slotRequestDTO));
    }

    @GetMapping("/{id}/activate")
    protected ResponseEntity<Boolean> disableSlot(@PathVariable("id") Long id) throws SlotNotFoundException {
        return ResponseEntity.ok(slotService.updateStatus(id, Status.ACTIVE));
    }

    @GetMapping("/{id}/inactivate")
    protected ResponseEntity<Boolean> enableSlot(@PathVariable("id") Long id) throws SlotNotFoundException {
        return ResponseEntity.ok(slotService.updateStatus(id, Status.INACTIVE));
    }
}
