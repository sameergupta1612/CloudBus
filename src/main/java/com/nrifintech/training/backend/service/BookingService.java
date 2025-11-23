package com.nrifintech.training.backend.service;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import com.nrifintech.training.backend.dto.VehicleDTO;
import com.nrifintech.training.backend.exception.*;
import com.nrifintech.training.backend.mapper.UserMapper;
import com.nrifintech.training.backend.model.*;
import com.nrifintech.training.backend.repository.*;
import com.nrifintech.training.backend.util.RouteUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import com.nrifintech.training.backend.dto.BookSeatRequestDTO;
import com.nrifintech.training.backend.dto.TicketDTO;
import com.nrifintech.training.backend.mapper.TicketMapper;

import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BookingService {
	@Value("${config.booking.open.window.in-minutes}")
	private Long BOOKING_WINDOW_OPENS;
	@Value("${config.booking.close.window.in-minutes}")
	private long BOOKING_WINDOW_CLOSES;
	@Value("${config.cancellation.open.window.in-minutes}")
	private long CANCELLATION_WINDOW;
	@Value("${config.bus.speed-in-kmph}")
	private double VEHICLE_SPEED_IN_KMPH;
	@Value("${config.inter-stop-distance-in-km}")
	private double INTER_STOP_DISTANCE_IN_KM;
	private final BookingRepository bookingRepository;
	private final SlotRepository slotRepository;
	private final UserRepository userRepository;
	private final BusStopRepository busStopRepository;
	private final TicketMapper ticketMapper;
	private final SlotService slotService;
	private final BusRouteService busRouteService;
	private final RouteUtils utils;
	private final EmailService emailService;
	private final UserMapper userMapper;

	public boolean checkAvailability (LocalDate tripDate, Long slotId, int seatCount) throws SlotNotFoundException {
		VehicleDTO vehicleDTO = slotService.getVehicleDTOBySlotId(slotId);
		int totalCapacity = vehicleDTO.getCapacity();
		int bookedSeats = bookingRepository.findSeatCountBySlotIdAndDate(tripDate, slotId);
		return totalCapacity - bookedSeats >= seatCount;
	}

	@Transactional(isolation = Isolation.SERIALIZABLE)
	public int getAvailableSeatsCount(
			Long boardingBusStopId,
			Long slotId,
			LocalDate date
	) throws SlotNotFoundException, BusStopNotAvailableOnRouteException {
		Slot slot = slotRepository.findById(slotId).orElseThrow(SlotNotFoundException::new);
		BusRoute busStop = slot.getRoute().getBusRoutes().stream()
				.filter(busRoute -> busRoute.getBusStop().getId().equals(boardingBusStopId))
				.findFirst()
				.orElseThrow(BusStopNotAvailableOnRouteException::new);

		LocalTime slotTime = LocalTime.of(slot.getStartTime().getHour(), slot.getStartTime().getMinute());
		LocalDateTime tripDateTime = LocalDateTime.of(date, slotTime);
		double distanceInKm = (slot.getDirection().equals(Direction.UP) ? busStop.getPosition() : slot.getRoute().getBusRoutes().size() - busStop.getPosition() - 1) * INTER_STOP_DISTANCE_IN_KM;
		double timeInHours = distanceInKm / VEHICLE_SPEED_IN_KMPH;
		LocalDateTime arrivalDateTime = tripDateTime.plusMinutes((long) (timeInHours * 60));
		LocalDate arrivalDate = arrivalDateTime.toLocalDate();
		tripDateTime = arrivalDate.isAfter(date) ? tripDateTime.minusDays(ChronoUnit.DAYS.between(arrivalDate, date)) : tripDateTime;
//		LocalDate tripDate = tripDateTime.toLocalDate();

		int totalBookings = bookingRepository.findSeatCountBySlotIdAndDate(tripDateTime.toLocalDate(), slotId);
//		List<TicketDTO> bookings = bookingRepository.test(tripDate, slotId).stream().map(ticketMapper::toDTO).toList();

		return slot.getVehicle().getCapacity() - totalBookings;
	}

	@Transactional(isolation = Isolation.SERIALIZABLE)
	public TicketDTO bookSeat(
			BookSeatRequestDTO bookSeatDTO,
			String email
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
			BusStopInactiveException,
			SlotInactiveException {
		if (bookSeatDTO.getSeatCount() <= 0 || bookSeatDTO.getSeatCount() > 6){
			throw new InvalidSeatCountException();
		}
		if (bookSeatDTO.getBoardingId().equals(bookSeatDTO.getUnboardingId())) {
			throw new InvalidBoardingUnboardingException();
		}

		Slot slot = slotRepository.findById(bookSeatDTO.getSlotId()).orElseThrow(SlotNotFoundException::new);

		if (slot.getStatus().equals(Status.INACTIVE)) {
			throw new SlotInactiveException();
		}

		busRouteService.checkBusStopAvailability(slot.getRoute().getId(), bookSeatDTO.getBoardingId());
		busRouteService.checkBusStopAvailability(slot.getRoute().getId(), bookSeatDTO.getUnboardingId());
		User user = userRepository.findUserByEmail(email).orElseThrow((UserNotFoundException::new));
		BusStop src = busStopRepository.findById(bookSeatDTO.getBoardingId()).orElseThrow(BusStopNotFoundException::new);
		BusStop dest = busStopRepository.findById(bookSeatDTO.getUnboardingId()).orElseThrow(BusStopNotFoundException::new);

		if (src.getStatus().equals(Status.INACTIVE) || dest.getStatus().equals(Status.INACTIVE)) {
			throw new BusStopInactiveException();
		}

		int startPosition = busRouteService.findPositionByRouteIdAndBusStopId(slot.getRoute().getId(), src.getId());
		int stopPosition = busRouteService.findPositionByRouteIdAndBusStopId(slot.getRoute().getId(), dest.getId());
		if (slot.getDirection().equals(Direction.UP) && startPosition > stopPosition) {
			throw new InvalidBoardingUnboardingException();
		} else if (slot.getDirection().equals(Direction.DOWN) && startPosition < stopPosition) {
			throw new InvalidBoardingUnboardingException();
		}
		int noOfStops = busRouteService.countIntermediateBusStops(slot.getRoute().getId(), src.getId(), dest.getId());

		LocalTime slotTime = LocalTime.of(slot.getStartTime().getHour(), slot.getStartTime().getMinute(), 0);
		LocalDateTime tripDateTime = LocalDateTime.of(bookSeatDTO.getDate(), slotTime);

		double distanceInKm = (slot.getDirection().equals(Direction.UP) ? startPosition : (slot.getRoute().getBusRoutes().size() - startPosition - 1)) * INTER_STOP_DISTANCE_IN_KM;
		double timeInHours = distanceInKm / VEHICLE_SPEED_IN_KMPH;
		LocalDateTime arrivalDateWithTime = tripDateTime.plusMinutes((long) (timeInHours * 60));
		LocalDate arrivalDate = arrivalDateWithTime.toLocalDate();

		tripDateTime = arrivalDate.isAfter(bookSeatDTO.getDate()) ? tripDateTime.minusDays(ChronoUnit.DAYS.between(arrivalDate, bookSeatDTO.getDate())) : tripDateTime;
		arrivalDateWithTime = arrivalDate.isAfter(bookSeatDTO.getDate()) ? arrivalDateWithTime.minusDays(ChronoUnit.DAYS.between(arrivalDate, bookSeatDTO.getDate())) : arrivalDateWithTime;

		if (!checkAvailability(tripDateTime.toLocalDate(), bookSeatDTO.getSlotId(), bookSeatDTO.getSeatCount())) {
			throw new SeatUnavailableException();
		}

		LocalDateTime slotDateTimeBookingOpens = tripDateTime.minusMinutes(BOOKING_WINDOW_OPENS);
		LocalDateTime slotDateTimeBookingCloses = tripDateTime.minusMinutes(BOOKING_WINDOW_CLOSES);
		LocalDateTime now = LocalDateTime.now();

		if (now.isBefore(slotDateTimeBookingOpens) || now.isAfter(slotDateTimeBookingCloses)) {
			throw new BookingWindowClosed();
		}

		Booking booking = Booking.builder()
				.pnr(UUID.randomUUID().toString())
				.slot(slot)
				.date(arrivalDateWithTime)
				.tripDate(tripDateTime.toLocalDate())
				.seatCount(bookSeatDTO.getSeatCount())
				.status(BookingStatus.BOOKED)
				.fare(utils.calculateFare(noOfStops, slot.getVehicle().getFarePerKm()) * bookSeatDTO.getSeatCount())
				.user(user)
				.source(src)
				.destination(dest)
				.build();
		booking = bookingRepository.save(booking);
		TicketDTO ticketDTO = ticketMapper.toDTO(booking);
		emailService.sendTicketViaMail(ticketDTO, userMapper.toDTO(user), MailType.CONFIRMATION);
		return ticketDTO;
	}

	public void cancelBooking(String pnr, String email) throws TicketNotFoundException, EmailNotSentException, IOException, BookingAlreadyCancelledException, CancellationWindowClosed {
        Booking booking = bookingRepository.findByPnrAndEmail(pnr, email).orElseThrow(TicketNotFoundException::new);
		if (booking.getStatus().equals(BookingStatus.CANCELLED)) {
			throw new BookingAlreadyCancelledException();
		}
		LocalTime slotTime = LocalTime.of(booking.getSlot().getStartTime().getHour(), booking.getSlot().getStartTime().getMinute());
		LocalDateTime tripDateTime = LocalDateTime.of(booking.getTripDate(), slotTime);
		if (LocalDateTime.now().isAfter(tripDateTime.minusMinutes(CANCELLATION_WINDOW))) {
			throw new CancellationWindowClosed();
		}
        booking.setStatus(BookingStatus.CANCELLED);
		emailService.sendTicketViaMail(ticketMapper.toDTO(booking), userMapper.toDTO(booking.getUser()), MailType.CANCELLATION);
        bookingRepository.save(booking);
    }

	public List<TicketDTO> getBookingsByUser(String email) {
		List<Booking> bookings = bookingRepository.findBookingsByUserEmailOrderByBookedOn(email);
        return bookings.stream().map(ticketMapper::toDTO).toList();
	}

	public TicketDTO getBooking(String pnr) throws BookingNotFoundException {
		return ticketMapper.toDTO(bookingRepository.findById(pnr).orElseThrow(BookingNotFoundException::new));
	}

	@Async
	public void cancellationEffect(String pnr) {
		try {
			Booking booking = bookingRepository.findById(pnr).orElseThrow(BookingNotFoundException::new);
			emailService.sendTicketViaMail(ticketMapper.toDTO(booking), userMapper.toDTO(booking.getUser()), MailType.CANCELLATION);
		} catch (BookingNotFoundException | EmailNotSentException | IOException e) {
			throw new RuntimeException(e);
		}
	}
}
