package com.hiberus.paymentinitiation.unit.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import com.hiberus.paymentinitiation.domain.model.Account;
import com.hiberus.paymentinitiation.domain.model.InstructedAmount;
import com.hiberus.paymentinitiation.domain.model.PaymentOrder;
import com.hiberus.paymentinitiation.domain.model.PaymentOrderStatus;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PaymentOrderTest {

    @Test
    void shouldCreateAcceptedPaymentOrder() {
        final Instant now = Instant.parse("2026-03-23T18:00:00Z");

        final PaymentOrder paymentOrder = PaymentOrder.createAccepted(
                "PO-12345678",
                "EXT-1",
                new Account("EC12DEBTOR"),
                new Account("EC98CREDITOR"),
                new InstructedAmount(new BigDecimal("150.75"), "USD"),
                "Factura 001-123",
                LocalDate.of(2026, 3, 23),
                now
        );

        assertThat(paymentOrder.getPaymentOrderId()).isEqualTo("PO-12345678");
        assertThat(paymentOrder.getExternalReference()).isEqualTo("EXT-1");
        assertThat(paymentOrder.getStatus()).isEqualTo(PaymentOrderStatus.ACCEPTED);
        assertThat(paymentOrder.getCreatedAt()).isEqualTo(now);
        assertThat(paymentOrder.getLastUpdatedAt()).isEqualTo(now);
    }

    @Test
    void shouldMarkPaymentOrderAsSettled() {
        final Instant createdAt = Instant.parse("2026-03-23T18:00:00Z");
        final Instant updatedAt = Instant.parse("2026-03-23T19:00:00Z");

        final PaymentOrder paymentOrder = PaymentOrder.createAccepted(
                "PO-12345678",
                "EXT-1",
                new Account("EC12DEBTOR"),
                new Account("EC98CREDITOR"),
                new InstructedAmount(new BigDecimal("150.75"), "USD"),
                "Factura 001-123",
                LocalDate.of(2026, 3, 23),
                createdAt
        );

        final PaymentOrder settledPaymentOrder = paymentOrder.markAsSettled(updatedAt);

        assertThat(settledPaymentOrder.getStatus()).isEqualTo(PaymentOrderStatus.SETTLED);
        assertThat(settledPaymentOrder.getCreatedAt()).isEqualTo(createdAt);
        assertThat(settledPaymentOrder.getLastUpdatedAt()).isEqualTo(updatedAt);
    }
}