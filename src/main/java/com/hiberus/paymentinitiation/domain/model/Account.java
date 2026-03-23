package com.hiberus.paymentinitiation.domain.model;

import java.util.Objects;

public record Account(String iban) {

    public Account {
        Objects.requireNonNull(iban, "iban must not be null");

        if (iban.isBlank()) {
            throw new IllegalArgumentException("iban must not be blank");
        }
    }
}