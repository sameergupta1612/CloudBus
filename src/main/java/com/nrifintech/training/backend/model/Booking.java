package com.nrifintech.training.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SourceType;
import org.springframework.core.annotation.Order;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "bookings")
@Order(8)
public class Booking {
    @Id
    private String pnr;
    @ManyToOne
    @JoinColumn(name = "slot_id", nullable = false)
    private Slot slot;
    @Column(name = "booking_date", nullable = false)
    private LocalDateTime date;
    @Column(name = "trip_date", nullable = false)
    private LocalDate tripDate;
    @Column(name = "seat_count")
    @Min(value = 1, message = "Seat count should be at least 1")
    @Max(value = 6, message = "Seat count should be at most 6")
    private int seatCount;
    @Enumerated(EnumType.STRING)
    private BookingStatus status = BookingStatus.BOOKED;
    @Min(value = 0, message = "Fare should be at least 0")
    private double fare;
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @ManyToOne
    @JoinColumn(name = "source_id", nullable = false)
    private BusStop source;
    @ManyToOne
    @JoinColumn(name = "destination_id", nullable = false)
    private BusStop destination;
    @CreationTimestamp(source = SourceType.DB)
    @Column(name = "booked_on", nullable = false, updatable = false)
    private Instant bookedOn;
}