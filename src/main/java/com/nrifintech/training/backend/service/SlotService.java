package com.nrifintech.training.backend.service;

import com.nrifintech.training.backend.dto.SlotDTO;
import com.nrifintech.training.backend.dto.SlotRequestDTO;
import com.nrifintech.training.backend.exception.EmailNotSentException;
import com.nrifintech.training.backend.exception.RouteNotFoundException;
import com.nrifintech.training.backend.exception.VehicleNotFoundException;
import com.nrifintech.training.backend.mapper.SlotMapper;
import com.nrifintech.training.backend.mapper.TicketMapper;
import com.nrifintech.training.backend.mapper.UserMapper;
import com.nrifintech.training.backend.model.*;
import com.nrifintech.training.backend.repository.RouteRepository;
import com.nrifintech.training.backend.repository.SlotRepository;
import com.nrifintech.training.backend.dto.VehicleDTO;
import com.nrifintech.training.backend.exception.SlotNotFoundException;
import com.nrifintech.training.backend.mapper.VehicleMapper;

import com.nrifintech.training.backend.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SlotService {
    private final RouteRepository routeRepository;
    private final VehicleRepository vehicleRepository;
    private final SlotRepository slotRepository;
    private final SlotMapper slotMapper;
    private final VehicleMapper vehicleMapper;
    private final EmailService emailService;
    private final UserMapper userMapper;
    private final TicketMapper ticketMapper;

    public boolean slotExistsByStartTimeAndRouteId(Long routeId, Time startTime) {
        return slotRepository.existsByStartTimeAndRouteId(startTime.getHour(), startTime.getMinute(), routeId);
    }

    public SlotDTO getSlotById(Long slotId) throws SlotNotFoundException {
        Slot slot = slotRepository.findById(slotId).orElseThrow(SlotNotFoundException::new);
        return slotMapper.toDTO(slot);
    }

    public List<SlotDTO> getAllSlots() {
        List<Slot> slots = slotRepository.findAll();
        return slots.stream()
                .map(slotMapper::toDTO)
                .collect(Collectors.toList());
    }

    public SlotDTO createSlot(Long routeId, SlotRequestDTO slotRequestDTO) throws RouteNotFoundException, VehicleNotFoundException {
        Route route = routeRepository.findById(routeId).orElseThrow(RouteNotFoundException::new);
        Vehicle vehicle = vehicleRepository.findById(slotRequestDTO.getVehicleRegNo()).orElseThrow(VehicleNotFoundException::new);
        Slot slot = Slot
                .builder()
                .route(route)
                .startTime(
                        Time
                                .builder()
                                .hour(slotRequestDTO.getStartTime().getHour())
                                .minute(slotRequestDTO.getStartTime().getMinute())
                                .build()
                )
                .direction(slotRequestDTO.getDirection())
                .vehicle(vehicle)
                .build();
        return slotMapper.toDTO(slotRepository.save(slot));
    }

    public SlotDTO updateSlot(Long id, SlotRequestDTO slotRequestDTO) throws SlotNotFoundException, VehicleNotFoundException {
        Slot slot = slotRepository.findById(id).orElseThrow(SlotNotFoundException::new);
        Vehicle vehicle = vehicleRepository.findById(slotRequestDTO.getVehicleRegNo()).orElseThrow(VehicleNotFoundException::new);
        slot.setStartTime(
                Time
                        .builder()
                        .hour(slotRequestDTO.getStartTime().getHour())
                        .minute(slotRequestDTO.getStartTime().getMinute())
                        .build()
        );
        slot.setDirection(slotRequestDTO.getDirection());
        slot.setVehicle(vehicle);
        return slotMapper.toDTO(slotRepository.save(slot));
    }

    public boolean updateStatus(Long slotId, Status status) throws SlotNotFoundException {
        Slot slot = slotRepository.findById(slotId).orElseThrow(SlotNotFoundException::new);
        if (slot.getStatus().equals(status)) {
            return false;
        }
        slot.setStatus(status);
        slotRepository.save(slot);
        statusChangeEffect(slotId);
        return true;
    }

    public VehicleDTO getVehicleDTOBySlotId(Long slotId) throws SlotNotFoundException {
        Slot slot = slotRepository.findById(slotId).orElseThrow(SlotNotFoundException::new);
        return vehicleMapper.toDTO(slot.getVehicle());
    }

    @Async
    public void statusChangeEffect(Long slotId) {
        try {
            Slot slot = slotRepository.findById(slotId).orElseThrow(SlotNotFoundException::new);
            if (slot.getStatus().equals(Status.INACTIVE)) {
                LocalTime slotTime = LocalTime.of(slot.getStartTime().getHour(), slot.getStartTime().getMinute());
                slot.getBookings()
                        .stream()
                        .filter(booking -> {
                            LocalDateTime tripDateTime = LocalDateTime.of(booking.getTripDate(), slotTime);
                            return tripDateTime.isAfter(LocalDateTime.now());
                        })
                        .forEach(booking -> {
                            booking.setStatus(BookingStatus.CANCELLED);
                            try {
                                emailService.sendTicketViaMail(ticketMapper.toDTO(booking), userMapper.toDTO(booking.getUser()), MailType.CANCELLATION);
                            } catch (EmailNotSentException | IOException e) {
                                throw new RuntimeException(e);
                            }
                        });
                slotRepository.save(slot);
            }
        } catch (SlotNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
}
