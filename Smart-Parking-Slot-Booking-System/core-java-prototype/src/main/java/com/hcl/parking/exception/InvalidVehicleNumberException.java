package com.hcl.parking.exception;

public class InvalidVehicleNumberException extends RuntimeException {
    public InvalidVehicleNumberException(String message) {
        super(message);
    }
}