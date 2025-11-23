package com.nrifintech.training.backend.repository;

import com.nrifintech.training.backend.model.Booking;
import com.nrifintech.training.backend.projection.BookingSummaryByRoute;
import com.nrifintech.training.backend.projection.BookingSummaryBySlot;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, String> {
    @Query ("select coalesce(sum(b.seatCount), 0) from Booking b where b.tripDate = :tripDate and b.slot.id=:slotId and b.status='BOOKED'")
    Integer findSeatCountBySlotIdAndDate(@Param("tripDate") LocalDate tripDate, @Param("slotId") Long slotId);

    @Query ("select b from Booking b where b.tripDate = :tripDate and b.slot.id=:slotId and b.status='BOOKED'")
    List<Booking> test(@Param("tripDate") LocalDate tripDate, @Param("slotId") Long slotId);

    @Query("select " +
                "route.id as routeId, " +
                "slot.id as slotId, " +
                "coalesce(avg(trip.totalSeatCount / trip.s.vehicle.capacity) * 100, 0) as averageSeatOccupancyPercentage, " +
                "coalesce(sum(trip.revenue), 0) as totalRevenue, " +
                "coalesce(avg(trip.cancellationCount / trip.bookingCount), 0) as averageCancellationRate " +
            "from (" +
                "select " +
                    "booking.slot as s, " +
                    "booking.tripDate as trip_date, " +
                    "sum(case when(booking.status = 'CANCELLED') then 0 else booking.seatCount end) as totalSeatCount, " +
                    "sum(case when(booking.status = 'CANCELLED') then 0 else booking.fare end) as revenue, " +
                    "sum(case when(booking.status = 'CANCELLED') then 1 else 0 end) as cancellationCount, " +
                    "count(*) as bookingCount " +
                "from Booking booking " +
                "where booking.tripDate between :startDate and :endDate " +
                "group by booking.slot.id, booking.tripDate" +
            ") as trip " +
            "right join Slot slot " +
                "on slot.id = trip.s.id " +
            "right join Route route " +
                "on route.id = slot.route.id " +
            "group by route, slot " +
            "order by route.id, slot.id")
    List<BookingSummaryBySlot> getBookingSummaryBySlot(LocalDate startDate, LocalDate endDate);

    @Query("select " +
            "slot.route.id as routeId, " +
            "slot.id as slotId, " +
                "coalesce(avg(trip.totalSeatCount / trip.s.vehicle.capacity) * 100, 0) as averageSeatOccupancyPercentage, " +
                "coalesce(sum(trip.revenue), 0) as totalRevenue, " +
                "coalesce(avg(trip.cancellationCount / trip.bookingCount), 0) as averageCancellationRate " +
            "from (" +
                "select " +
                    "booking.slot as s, " +
                    "booking.tripDate as trip_date, " +
                    "sum(case when(booking.status = 'CANCELLED') then 0 else booking.seatCount end) as totalSeatCount, " +
                    "sum(case when(booking.status = 'CANCELLED') then 0 else booking.fare end) as revenue, " +
                    "sum(case when(booking.status = 'CANCELLED') then 1 else 0 end) as cancellationCount, " +
                    "count(*) as bookingCount " +
                "from Booking booking " +
                "where booking.tripDate between :startDate and :endDate " +
                "and booking.slot.route.id = :routeId " +
                "group by booking.slot.id, booking.tripDate" +
            ") as trip " +
            "right join Slot slot " +
//                "on slot.id = trip.s.id and slot.route.id=:routeId " +
            "on slot.id = trip.s.id " +
            "where slot.route.id=:routeId " +
            "group by slot.route.id, slot")
    List<BookingSummaryBySlot> getBookingSummaryBySlotWithRouteId(Long routeId, LocalDate startDate, LocalDate endDate);

    @Query("select " +
                "route.id as routeId, " +
                "coalesce(avg(trip.totalSeatCount / trip.s.vehicle.capacity) * 100, 0) as averageSeatOccupancyPercentage, " +
                "coalesce(sum(trip.revenue), 0) as totalRevenue, " +
                "coalesce(avg(trip.cancellationCount / trip.bookingCount), 0) as averageCancellationRate " +
            "from (" +
                "select " +
                    "booking.slot as s, " +
                    "booking.date as trip_date, " +
                    "sum(case when(booking.status = 'CANCELLED') then 0 else booking.seatCount end) as totalSeatCount, " +
                    "sum(case when(booking.status = 'CANCELLED') then 0 else booking.fare end) as revenue, " +
                    "sum(case when(booking.status = 'CANCELLED') then 1 else 0 end) as cancellationCount, " +
                    "count(*) as bookingCount " +
                "from Booking booking " +
                "where booking.tripDate between :startDate and :endDate " +
                "group by booking.slot.id, booking.tripDate" +
            ") as trip " +
            "right join Slot slot " +
                "on slot.id = trip.s.id " +
            "right join Route route " +
                "on route.id = slot.route.id " +
            "group by route " +
            "order by route.id")
    List<BookingSummaryByRoute> getBookingSummaryByRoute(LocalDate startDate, LocalDate endDate);

    @Query("select " +
                "booking " +
            "from Booking booking " +
            "where booking.user.credentials.email=:email " +
            "order by booking.bookedOn desc")
    List<Booking> findBookingsByUserEmailOrderByBookedOn(@Param("email") String email);

    @Query("select " +
                "booking " +
            "from Booking booking " +
            "where booking.pnr=:pnr and booking.user.credentials.email=:email")
    Optional<Booking> findByPnrAndEmail(String pnr, String email);
}
