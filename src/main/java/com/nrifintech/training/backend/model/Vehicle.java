package com.nrifintech.training.backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import lombok.*;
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
@Table(name = "vehicles")
@Order(3)
public class Vehicle {
    @Id
    @Column(name = "registration_number")
    private String registrationNumber;
    private int capacity;
    @Enumerated(EnumType.STRING)
    @Builder.Default private Status status = Status.ACTIVE;
    @OneToMany(mappedBy = "vehicle", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @ToString.Exclude private List<Slot> slots;
    @Enumerated(EnumType.STRING)
    private AC ac;
    @Enumerated(EnumType.STRING)
    private Wifi wifi;
    @Enumerated(EnumType.STRING)
    private VehicleType type;
    @Min(value = 1, message = "Fare/Km must be greater than 0")
    private double farePerKm;
    @CreationTimestamp(source = SourceType.DB)
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @UpdateTimestamp(source = SourceType.DB)
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}