package com.hiberus.paymentinitiation.domain.exception;

public class BusinessValidationException extends RuntimeException {

    public BusinessValidationException(final String message) {
        super(message);
    }
}