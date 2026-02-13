package com.carwash.car_service.exception;

public class CarOperationException extends RuntimeException {
    public CarOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}


