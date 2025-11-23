package com.nrifintech.training.backend.util;

import com.nrifintech.training.backend.dto.TimeDTO;
import com.nrifintech.training.backend.model.Time;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Calendar;
import java.util.Date;

import static org.apache.commons.lang3.time.TimeZones.GMT;

@Component
@RequiredArgsConstructor
public class RouteUtils {
    @Value("${config.inter-stop-distance-in-km}")
    private double INTER_STOP_DISTANCE_IN_KM;
    @Value("${config.bus.speed-in-kmph}")
    private double BUS_SPEED_IN_KMPH;
    private final DateTime dateTime;
    public LocalDateTime calculateExpectedDateTimeFromDateAndSourceTime(LocalDate date, Time startTime, int noOfStops) {
        double distance = noOfStops * INTER_STOP_DISTANCE_IN_KM;
        double time = distance / BUS_SPEED_IN_KMPH;

        LocalTime localTime = LocalTime.of(startTime.getHour(), startTime.getMinute());
        LocalDateTime localDateTime = LocalDateTime.of(date, localTime);

        int travelTimeInHours = (int)time;
        int travelTimeInMinutes = (int)((time - (int)time) * 60);

        localDateTime = localDateTime.plusHours(travelTimeInHours);
        localDateTime = localDateTime.plusMinutes(travelTimeInMinutes);
        return localDateTime;
    }
    public TimeDTO addHours(TimeDTO time, double hours) {
        int totalMinutes = (int) (hours * 60);
        int currentTotalMinutes = time.getHour() * 60 + time.getMinute();
        int newTotalMinutes = currentTotalMinutes + totalMinutes;

        return TimeDTO
                .builder()
                .hour((newTotalMinutes / 60) % 24)
                .minute(newTotalMinutes % 60)
                .build();
    }
    public TimeDTO getTime(double hours) {
        int totalMinutes = (int) (hours * 60);
        return TimeDTO
                .builder()
                .hour((totalMinutes / 60) % 24)
                .minute(totalMinutes % 60)
                .build();
    }
    public double calculateFare(int noOfStops, double farePerKm) {
        double distance = noOfStops * INTER_STOP_DISTANCE_IN_KM;
        return distance * farePerKm;
    }
    public double calculateDistance(int noOfStops) {
        return noOfStops * INTER_STOP_DISTANCE_IN_KM;
    }
    public double calculateTimeInHours(int noOfStops) {
        return noOfStops * INTER_STOP_DISTANCE_IN_KM / BUS_SPEED_IN_KMPH;
    }
}
