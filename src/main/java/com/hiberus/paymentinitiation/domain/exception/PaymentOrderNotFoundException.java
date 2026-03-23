package com.hiberus.paymentinitiation.domain.exception;

public class PaymentOrderNotFoundException extends RuntimeException {

    public PaymentOrderNotFoundException(final String paymentOrderId) {
        super("Payment order %s was not found".formatted(paymentOrderId));
    }
}