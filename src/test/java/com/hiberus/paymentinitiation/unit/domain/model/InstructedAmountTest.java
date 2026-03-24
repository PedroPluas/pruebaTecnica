package com.hiberus.paymentinitiation.unit.domain.model;

import com.hiberus.paymentinitiation.domain.model.InstructedAmount;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InstructedAmountTest {

    @Test
    void shouldCreateInstructedAmountWhenValuesAreValid() {
        final InstructedAmount instructedAmount = new InstructedAmount(
                new BigDecimal("150.75"),
                "USD"
        );

        assertThat(instructedAmount.amount()).isEqualByComparingTo("150.75");
        assertThat(instructedAmount.currency()).isEqualTo("USD");
    }

    @Test
    void shouldThrowExceptionWhenAmountIsNull() {
        assertThatThrownBy(() -> new InstructedAmount(null, "USD"))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("amount must not be null");
    }

    @Test
    void shouldThrowExceptionWhenCurrencyIsNull() {
        assertThatThrownBy(() -> new InstructedAmount(new BigDecimal("10.00"), null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("currency must not be null");
    }

    @Test
    void shouldThrowExceptionWhenAmountIsZero() {
        assertThatThrownBy(() -> new InstructedAmount(BigDecimal.ZERO, "USD"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("amount must be greater than zero");
    }

    @Test
    void shouldThrowExceptionWhenAmountIsNegative() {
        assertThatThrownBy(() -> new InstructedAmount(new BigDecimal("-1.00"), "USD"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("amount must be greater than zero");
    }

    @Test
    void shouldThrowExceptionWhenCurrencyIsBlank() {
        assertThatThrownBy(() -> new InstructedAmount(new BigDecimal("10.00"), " "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("currency must not be blank");
    }

    @Test
    void shouldThrowExceptionWhenCurrencyLengthIsNotThree() {
        assertThatThrownBy(() -> new InstructedAmount(new BigDecimal("10.00"), "US"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("currency must have exactly 3 characters");
    }
}