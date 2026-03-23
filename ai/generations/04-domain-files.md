# 04 - Domain Files

Te dejo los 4 archivos, manteniendo el modelo pequeño, claro y alineado con lo que ya definimos del contrato REST, 
los samples SOAP y la arquitectura hexagonal. Los campos base responden al request de creación visto en Postman y a los 
datos/estados identificados en los XML (paymentOrderId, status, lastUpdate, ACCEPTED, SETTLED).

## `src/main/java/com/hiberus/paymentinitiation/domain/model/Account.java`

```java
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
```

## `src/main/java/com/hiberus/paymentinitiation/domain/model/InstructedAmount.java`

```java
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
```

## `src/main/java/com/hiberus/paymentinitiation/domain/model/PaymentOrderStatus.java`

```java
package com.hiberus.paymentinitiation.domain.model;

public enum PaymentOrderStatus {
    ACCEPTED,
    SETTLED
}
```

## `src/main/java/com/hiberus/paymentinitiation/domain/model/PaymentOrder.java`

```java
package com.hiberus.paymentinitiation.domain.model;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;

public final class PaymentOrder {

    private final String paymentOrderId;
    private final String externalReference;
    private final Account debtorAccount;
    private final Account creditorAccount;
    private final InstructedAmount instructedAmount;
    private final String remittanceInformation;
    private final LocalDate requestedExecutionDate;
    private final PaymentOrderStatus status;
    private final Instant createdAt;
    private final Instant lastUpdatedAt;

    public PaymentOrder(
            final String paymentOrderId,
            final String externalReference,
            final Account debtorAccount,
            final Account creditorAccount,
            final InstructedAmount instructedAmount,
            final String remittanceInformation,
            final LocalDate requestedExecutionDate,
            final PaymentOrderStatus status,
            final Instant createdAt,
            final Instant lastUpdatedAt
    ) {
        this.paymentOrderId = validateText(paymentOrderId, "paymentOrderId");
        this.externalReference = validateText(externalReference, "externalReference");
        this.debtorAccount = Objects.requireNonNull(debtorAccount, "debtorAccount must not be null");
        this.creditorAccount = Objects.requireNonNull(creditorAccount, "creditorAccount must not be null");
        this.instructedAmount = Objects.requireNonNull(instructedAmount, "instructedAmount must not be null");
        this.remittanceInformation = validateText(remittanceInformation, "remittanceInformation");
        this.requestedExecutionDate = Objects.requireNonNull(
                requestedExecutionDate,
                "requestedExecutionDate must not be null"
        );
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.lastUpdatedAt = Objects.requireNonNull(lastUpdatedAt, "lastUpdatedAt must not be null");
    }

    public static PaymentOrder createAccepted(
            final String paymentOrderId,
            final String externalReference,
            final Account debtorAccount,
            final Account creditorAccount,
            final InstructedAmount instructedAmount,
            final String remittanceInformation,
            final LocalDate requestedExecutionDate,
            final Instant now
    ) {
        Objects.requireNonNull(now, "now must not be null");

        return new PaymentOrder(
                paymentOrderId,
                externalReference,
                debtorAccount,
                creditorAccount,
                instructedAmount,
                remittanceInformation,
                requestedExecutionDate,
                PaymentOrderStatus.ACCEPTED,
                now,
                now
        );
    }

    public PaymentOrder markAsSettled(final Instant updatedAt) {
        Objects.requireNonNull(updatedAt, "updatedAt must not be null");

        return new PaymentOrder(
                this.paymentOrderId,
                this.externalReference,
                this.debtorAccount,
                this.creditorAccount,
                this.instructedAmount,
                this.remittanceInformation,
                this.requestedExecutionDate,
                PaymentOrderStatus.SETTLED,
                this.createdAt,
                updatedAt
        );
    }

    public String getPaymentOrderId() {
        return paymentOrderId;
    }

    public String getExternalReference() {
        return externalReference;
    }

    public Account getDebtorAccount() {
        return debtorAccount;
    }

    public Account getCreditorAccount() {
        return creditorAccount;
    }

    public InstructedAmount getInstructedAmount() {
        return instructedAmount;
    }

    public String getRemittanceInformation() {
        return remittanceInformation;
    }

    public LocalDate getRequestedExecutionDate() {
        return requestedExecutionDate;
    }

    public PaymentOrderStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getLastUpdatedAt() {
        return lastUpdatedAt;
    }

    private static String validateText(final String value, final String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");

        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }

        return value;
    }
}
```
