package com.nrifintech.training.backend.util;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Calendar;

@Component
class DateTime {
    void set(LocalDateTime localDateTime, int hours, int minutes) {
        localDateTime = localDateTime.plusHours(hours);
        localDateTime = localDateTime.plusMinutes(minutes);
    }
    void add(Calendar calendar, int hours, int minutes) {
        calendar.add(Calendar.HOUR_OF_DAY, hours);
        calendar.add(Calendar.MINUTE, minutes);
    }
}
