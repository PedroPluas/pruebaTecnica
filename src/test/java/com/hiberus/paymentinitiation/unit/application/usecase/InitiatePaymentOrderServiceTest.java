package com.hiberus.paymentinitiation.unit.application.usecase;

import com.hiberus.paymentinitiation.application.port.in.InitiatePaymentOrderUseCase.InitiatePaymentOrderCommand;
import com.hiberus.paymentinitiation.application.port.out.PaymentOrderRepositoryPort;
import com.hiberus.paymentinitiation.application.usecase.InitiatePaymentOrderService;
import com.hiberus.paymentinitiation.domain.exception.BusinessValidationException;
import com.hiberus.paymentinitiation.domain.model.Account;
import com.hiberus.paymentinitiation.domain.model.InstructedAmount;
import com.hiberus.paymentinitiation.domain.model.PaymentOrder;
import com.hiberus.paymentinitiation.domain.model.PaymentOrderStatus;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class InitiatePaymentOrderServiceTest {

    @Mock
    private PaymentOrderRepositoryPort paymentOrderRepositoryPort;

    @Test
    void shouldInitiatePaymentOrderWhenRequestIsValid() {
        final Clock clock = Clock.fixed(
                Instant.parse("2026-03-23T18:00:00Z"),
                ZoneOffset.UTC
        );

        final InitiatePaymentOrderService service =
                new InitiatePaymentOrderService(paymentOrderRepositoryPort, clock);

        final InitiatePaymentOrderCommand command = new InitiatePaymentOrderCommand(
                "EXT-1",
                new Account("EC12DEBTOR"),
                new Account("EC98CREDITOR"),
                new InstructedAmount(new BigDecimal("150.75"), "USD"),
                "Factura 001-123",
                LocalDate.of(2026, 3, 23)
        );

        when(paymentOrderRepositoryPort.save(any(PaymentOrder.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        final PaymentOrder result = service.initiate(command);

        assertThat(result.getPaymentOrderId()).startsWith("PO-");
        assertThat(result.getExternalReference()).isEqualTo("EXT-1");
        assertThat(result.getStatus()).isEqualTo(PaymentOrderStatus.ACCEPTED);
        assertThat(result.getCreatedAt()).isEqualTo(Instant.parse("2026-03-23T18:00:00Z"));

        verify(paymentOrderRepositoryPort).save(any(PaymentOrder.class));
    }

    @Test
    void shouldThrowExceptionWhenRequestedExecutionDateIsInThePast() {
        final Clock clock = Clock.fixed(
                Instant.parse("2026-03-23T18:00:00Z"),
                ZoneOffset.UTC
        );

        final InitiatePaymentOrderService service =
                new InitiatePaymentOrderService(paymentOrderRepositoryPort, clock);

        final InitiatePaymentOrderCommand command = new InitiatePaymentOrderCommand(
                "EXT-1",
                new Account("EC12DEBTOR"),
                new Account("EC98CREDITOR"),
                new InstructedAmount(new BigDecimal("150.75"), "USD"),
                "Factura 001-123",
                LocalDate.of(2026, 3, 22)
        );

        assertThatThrownBy(() -> service.initiate(command))
                .isInstanceOf(BusinessValidationException.class)
                .hasMessage("requestedExecutionDate must not be in the past");
    }
}