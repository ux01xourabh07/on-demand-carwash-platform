package com.carwash.payment_service.exception;

public class ReceiptGenerationException extends RuntimeException {
    public ReceiptGenerationException(String message) {
        super(message);
    }
}
