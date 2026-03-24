package com.hiberus.paymentinitiation.unit.domain.model;

import com.hiberus.paymentinitiation.domain.model.Account;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccountTest {

    @Test
    void shouldCreateAccountWhenIbanIsValid() {
        final Account account = new Account("EC12DEBTOR");

        assertThat(account.iban()).isEqualTo("EC12DEBTOR");
    }

    @Test
    void shouldThrowExceptionWhenIbanIsNull() {
        assertThatThrownBy(() -> new Account(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("iban must not be null");
    }

    @Test
    void shouldThrowExceptionWhenIbanIsBlank() {
        assertThatThrownBy(() -> new Account(" "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("iban must not be blank");
    }
}