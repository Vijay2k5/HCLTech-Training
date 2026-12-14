package com.hcl.parking.exception;

public class SlotUnavailableException extends Exception {
    public SlotUnavailableException(String message) {
        super(message);
    }

    public SlotUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}