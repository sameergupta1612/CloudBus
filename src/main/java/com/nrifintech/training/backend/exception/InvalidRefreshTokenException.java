package com.nrifintech.training.backend.exception;

public class InvalidRefreshTokenException extends Exception {
    public InvalidRefreshTokenException() {
        super("Invalid refresh token");
    }
}