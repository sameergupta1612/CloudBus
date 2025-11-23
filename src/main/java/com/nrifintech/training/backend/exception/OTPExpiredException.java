package com.nrifintech.training.backend.exception;

public class OTPExpiredException extends Exception {
    public OTPExpiredException() {
        super("OTP expired");
    }
}
