package com.nrifintech.training.backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.core.annotation.Order;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "bus_routes")
@Order(6)
public class BusRoute {
    @EmbeddedId
    private BusRoutePK id;
    @ManyToOne
    @MapsId("routeId")
    @JoinColumn(name = "route_id")
    private Route route;
    @ManyToOne
    @MapsId("busStopId")
    @JoinColumn(name = "bus_stop_id")
    private BusStop busStop;
    @Column(name = "position")
    private int position;
}