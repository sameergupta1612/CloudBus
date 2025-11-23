package com.nrifintech.training.backend.exception;

public class SlotNotFoundException extends Exception{
	public SlotNotFoundException() {
        super("Slot not found");
    }
}
