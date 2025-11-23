package com.nrifintech.training.backend.exception;

public class InvalidOTPException extends Exception{
	public InvalidOTPException() {
		super("Invalid OTP");
	}
}
