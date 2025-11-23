package com.nrifintech.training.backend.repository;

import com.nrifintech.training.backend.model.Slot;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SlotRepository extends JpaRepository<Slot, Long> {
    @Query("select " +
                "case " +
                    "when count(slot) > 0 " +
                        "then TRUE " +
                        "else FALSE " +
                "end " +
            "from Slot slot " +
            "where slot.startTime.hour = :hour " +
                "and slot.startTime.minute = :minute " +
                "and slot.route.id = :routeId")
    boolean existsByStartTimeAndRouteId(@Param("hour") int hour, @Param("minute") int minute, @Param("routeId") Long routeId);
}
