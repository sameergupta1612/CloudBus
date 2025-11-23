package com.nrifintech.training.backend.exception;

public class BookingAlreadyCancelledException extends Exception{
	public BookingAlreadyCancelledException() {
		super("Booking already cancelled!");
	}
}
