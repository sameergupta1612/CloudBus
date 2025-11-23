package com.nrifintech.training.backend.exception;

public class BookingNotFoundException extends Exception{
	public BookingNotFoundException() {
		super("Booking not found");
	}
}
