package com.nrifintech.training.backend.service;

import com.nrifintech.training.backend.dto.BusStopDTO;
import com.nrifintech.training.backend.dto.BusStopInfoDTO;
import com.nrifintech.training.backend.dto.BusStopRequestDTO;
import com.nrifintech.training.backend.dto.BusStopUpdateDTO;
import com.nrifintech.training.backend.exception.BusStopAlreadyExistsException;
import com.nrifintech.training.backend.exception.BusStopNotFoundException;
import com.nrifintech.training.backend.mapper.BusStopInfoMapper;
import com.nrifintech.training.backend.mapper.BusStopMapper;
import com.nrifintech.training.backend.model.BookingStatus;
import com.nrifintech.training.backend.model.BusStop;
import com.nrifintech.training.backend.model.BusStopSortBy;
import com.nrifintech.training.backend.model.Status;
import com.nrifintech.training.backend.repository.BusStopRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.util.MethodInvocationRecorder;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BusStopService {
    private final BusStopRepository busStopRepository;
    private final BusStopMapper busStopMapper;
    private final BusStopInfoMapper busStopInfoMapper;
    private final BookingService bookingService;

    public boolean nameExists(String name) {
        return busStopRepository.existsByName(name);
    }

    public List<BusStopDTO> searchBusStops(String search) {
        return busStopRepository.findByNameContainingIgnoreCaseAndStatus(search, Status.ACTIVE)
                .stream()
                .map(busStopMapper::toDTO)
                .toList();
    }

    public BusStopDTO getBusStopById(Long id) throws BusStopNotFoundException {
        BusStop busStop = busStopRepository.findById(id).orElseThrow(BusStopNotFoundException::new);
        return busStopMapper.toDTO(busStop);
    }

    public BusStopInfoDTO getBusStopInfoById(Long id) throws BusStopNotFoundException {
        BusStop busStop = busStopRepository.findById(id).orElseThrow(BusStopNotFoundException::new);
        return busStopInfoMapper.toDTO(busStop);
    }

    public List<BusStopInfoDTO> getAllBusStops (){
        return busStopRepository.findAllByOrderByUpdatedAtDesc().stream().map(busStopInfoMapper::toDTO).toList();
    }

   public BusStopInfoDTO addBusStop (BusStopRequestDTO busStopRequestDTO) throws BusStopAlreadyExistsException {
       if (busStopRepository.existsByName(busStopRequestDTO.getName())) {
           throw new BusStopAlreadyExistsException();
       }
       BusStop busStop = BusStop
               .builder()
               .name(busStopRequestDTO.getName())
               .description(busStopRequestDTO.getDescription())
               .build();
       return busStopInfoMapper.toDTO(busStopRepository.save(busStop));
   }

    public BusStopInfoDTO updateBusStop (Long id, BusStopUpdateDTO busStopUpdateDTO) throws BusStopNotFoundException, BusStopAlreadyExistsException {
         BusStop busStop = busStopRepository.findById(id).orElseThrow(BusStopNotFoundException::new);
         if (!busStop.getName().equals(busStopUpdateDTO.getName()) && busStopRepository.existsByName(busStopUpdateDTO.getName())) {
             throw new BusStopAlreadyExistsException();
         }
         busStop.getBusRoutes().stream().map(busRoute -> busRoute.getRoute().getSlots() != null ? busRoute.getRoute().getSlots().size() : 0).reduce(0, Integer::sum);
         busStop.setName(busStopUpdateDTO.getName());
         busStop.setDescription(busStopUpdateDTO.getDescription());
         return busStopInfoMapper.toDTO(busStopRepository.save(busStop));
    }

    public boolean updateStatus(Long id, Status status) throws BusStopNotFoundException {
        BusStop busStop = busStopRepository.findById(id).orElseThrow(BusStopNotFoundException::new);
        if (busStop.getStatus().equals(status)) {
            return false;
        }
        busStop.setStatus(status);
        busStopRepository.save(busStop);
        statusChangeEffect(id);
        return true;
    }

    @Async
    public void statusChangeEffect(Long id) throws BusStopNotFoundException {
        BusStop busStop = busStopRepository.findById(id).orElseThrow(BusStopNotFoundException::new);
        if (busStop.getStatus().equals(Status.INACTIVE)) {
            busStop.getSourceBookings()
                    .stream()
                    .filter(booking -> {
                        LocalTime slotTime = LocalTime.of(booking.getSlot().getStartTime().getHour(), booking.getSlot().getStartTime().getMinute());
                        LocalDateTime tripDateTime = LocalDateTime.of(booking.getTripDate(), slotTime);
                        return tripDateTime.isAfter(LocalDateTime.now());
                    })
                    .forEach(booking -> {
                        booking.setStatus(BookingStatus.CANCELLED);
                        bookingService.cancellationEffect(booking.getPnr());
                    });
            busStop.getDestinationBookings()
                    .stream()
                    .filter(booking -> {
                        LocalTime slotTime = LocalTime.of(booking.getSlot().getStartTime().getHour(), booking.getSlot().getStartTime().getMinute());
                        LocalDateTime tripDateTime = LocalDateTime.of(booking.getTripDate(), slotTime);
                        return tripDateTime.isAfter(LocalDateTime.now());
                    })
                    .forEach(booking -> {
                        booking.setStatus(BookingStatus.CANCELLED);
                        bookingService.cancellationEffect(booking.getPnr());
                    });
            busStopRepository.save(busStop);
        }
    }
}
