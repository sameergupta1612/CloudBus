package com.nrifintech.training.backend.exception;

public class SlotInactiveException extends Exception {
    public SlotInactiveException() {
        super("Slot is inactive");
    }
}
