package com.nrifintech.training.backend.exception;

public class EmailNotSentException extends Exception{
	public EmailNotSentException() {
		super("Email could not be sent.");
	}
}
