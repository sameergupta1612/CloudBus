package com.nrifintech.training.backend.exception;

public class CancellationWindowClosed extends Exception {
    public CancellationWindowClosed() {
        super("Cancellation window is closed");
    }
}
