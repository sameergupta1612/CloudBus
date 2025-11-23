package com.nrifintech.training.backend.exception;

public class PasswordMatchException extends Exception{
	public PasswordMatchException() {
        super("New password matches with the current password");
    }
}
