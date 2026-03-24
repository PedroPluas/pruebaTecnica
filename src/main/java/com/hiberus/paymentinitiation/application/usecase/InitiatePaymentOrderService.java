package com.hiberus.paymentinitiation.application.usecase;

import com.hiberus.paymentinitiation.application.port.in.InitiatePaymentOrderUseCase;
import com.hiberus.paymentinitiation.application.port.out.PaymentOrderRepositoryPort;
import com.hiberus.paymentinitiation.domain.exception.BusinessValidationException;
import com.hiberus.paymentinitiation.domain.model.PaymentOrder;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public class InitiatePaymentOrderService implements InitiatePaymentOrderUseCase {

    private final PaymentOrderRepositoryPort paymentOrderRepositoryPort;
    private final Clock clock;

    public InitiatePaymentOrderService(
            final PaymentOrderRepositoryPort paymentOrderRepositoryPort,
            final Clock clock
    ) {
        this.paymentOrderRepositoryPort = Objects.requireNonNull(
                paymentOrderRepositoryPort,
                "paymentOrderRepositoryPort must not be null"
        );
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Override
    public PaymentOrder initiate(final InitiatePaymentOrderCommand command) {
        Objects.requireNonNull(command, "command must not be null");

        validateBusinessRules(command.requestedExecutionDate());

        final Instant now = Instant.now(clock);
        final String paymentOrderId = generatePaymentOrderId();

        final PaymentOrder paymentOrder = PaymentOrder.createAccepted(
                paymentOrderId,
                command.externalReference(),
                command.debtorAccount(),
                command.creditorAccount(),
                command.instructedAmount(),
                command.remittanceInformation(),
                command.requestedExecutionDate(),
                now
        );

        return paymentOrderRepositoryPort.save(paymentOrder);
    }

    private void validateBusinessRules(final LocalDate requestedExecutionDate) {
        if (requestedExecutionDate.isBefore(LocalDate.now(clock))) {
            throw new BusinessValidationException("requestedExecutionDate must not be in the past");
        }
    }

    private String generatePaymentOrderId() {
        return "PO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
    }
}
