package com.nrifintech.training.backend.controller;

import com.nrifintech.training.backend.exception.*;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.nrifintech.training.backend.dto.TicketDTO;
import com.nrifintech.training.backend.service.BookingService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.nrifintech.training.backend.dto.BookSeatRequestDTO;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/v1/booking")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookingService;

    @GetMapping("/seat-count")
    protected ResponseEntity<Integer> getAvailableSeatsCount(
            @RequestParam("boardingBusStopId") Long boardingBusStopId,
            @RequestParam("slotId") Long slotId,
            @RequestParam("date") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date
    ) throws SlotNotFoundException, BusStopNotAvailableOnRouteException {
        System.out.println("getAvailableSeatsCount");
        return ResponseEntity.ok(bookingService.getAvailableSeatsCount(boardingBusStopId, slotId, date));
    }

    @PostMapping("/book-seat")
    protected ResponseEntity<TicketDTO> bookSeat(
            @RequestBody BookSeatRequestDTO bookSeatDTO,
            HttpServletRequest request
    ) throws SlotNotFoundException,
            UserNotFoundException,
            BusStopNotFoundException,
            SeatUnavailableException,
            BusStopNotAvailableOnRouteException,
            InvalidBoardingUnboardingException,
            EmailNotSentException,
            IOException,
            BookingWindowClosed,
            InvalidSeatCountException,
            SlotInactiveException,
            BusStopInactiveException {
        String email = request.getUserPrincipal().getName();
        return ResponseEntity.ok(bookingService.bookSeat(bookSeatDTO, email));
    }

    @GetMapping("/{pnr}/cancel")
    protected ResponseEntity<String> cancelBooking(@PathVariable("pnr") String pnr, HttpServletRequest request) throws TicketNotFoundException, UserNotFoundException, EmailNotSentException, IOException, BookingAlreadyCancelledException, CancellationWindowClosed {
        String email = request.getUserPrincipal().getName();
        bookingService.cancelBooking(pnr, email);
        return ResponseEntity.ok("Cancellation successful!");
    }

    @GetMapping("")
    protected ResponseEntity<List<TicketDTO>> getBookingsByUser(HttpServletRequest req) {
        String userEmail = req.getUserPrincipal().getName();
        return ResponseEntity.ok(bookingService.getBookingsByUser(userEmail));
    }

    @GetMapping("/ticket/{pnr}")
    protected TicketDTO getBookingById(@PathVariable("pnr") String pnr) throws BookingNotFoundException {
        return bookingService.getBooking(pnr);
    }
}

