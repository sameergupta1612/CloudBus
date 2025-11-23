package com.nrifintech.training.backend.exception;

public class SlotStartTimeMatchException extends Exception {
    public SlotStartTimeMatchException() {
        super("Slot start time already exists");
    }
}
