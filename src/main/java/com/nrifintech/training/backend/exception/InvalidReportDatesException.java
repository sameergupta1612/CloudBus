package com.nrifintech.training.backend.exception;

public class InvalidReportDatesException extends Exception {
    public InvalidReportDatesException() {
        super("Start date cannot be after end date");
    }
}
