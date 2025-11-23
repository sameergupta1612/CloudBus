package com.nrifintech.training.backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SourceType;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.core.annotation.Order;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "slots")
@Order(7)
public class Slot {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;
    private Time startTime;
    @Enumerated(EnumType.STRING)
    @Builder.Default private Status status = Status.ACTIVE;
    @Enumerated(EnumType.STRING)
    private Direction direction;
    @ManyToOne
    @JoinColumn(name = "route_id", nullable = false)
    private Route route;
    @ManyToOne
    @JoinColumn(name = "vehicle_registration_number", nullable = false)
    private Vehicle vehicle;
    @OneToMany(mappedBy = "slot", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Booking> bookings;
    @CreationTimestamp(source = SourceType.DB)
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @UpdateTimestamp(source = SourceType.DB)
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}