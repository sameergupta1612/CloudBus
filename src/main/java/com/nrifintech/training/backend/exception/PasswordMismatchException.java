package com.nrifintech.training.backend.exception;

public class PasswordMismatchException extends Exception{
	public PasswordMismatchException() {
        super("You can not use your last password");
    }
}
