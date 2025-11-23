package com.nrifintech.training.backend.exception;

public class TicketNotFoundException extends Exception {
    public TicketNotFoundException() {
        super("Ticket Not Found");
    }
}
