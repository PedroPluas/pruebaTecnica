package com.hiberus.paymentinitiation.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

public record InstructedAmount(BigDecimal amount, String currency) {

    public InstructedAmount {
        Objects.requireNonNull(amount, "amount must not be null");
        Objects.requireNonNull(currency, "currency must not be null");

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount must be greater than zero");
        }

        if (currency.isBlank()) {
            throw new IllegalArgumentException("currency must not be blank");
        }

        if (currency.length() != 3) {
            throw new IllegalArgumentException("currency must have exactly 3 characters");
        }
    }
}