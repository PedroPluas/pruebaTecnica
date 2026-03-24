package com.hiberus.paymentinitiation.unit.application.usecase;

import com.hiberus.paymentinitiation.application.port.in.RetrievePaymentOrderStatusUseCase.PaymentOrderStatusView;
import com.hiberus.paymentinitiation.application.port.out.PaymentOrderRepositoryPort;
import com.hiberus.paymentinitiation.application.usecase.RetrievePaymentOrderStatusService;
import com.hiberus.paymentinitiation.domain.exception.PaymentOrderNotFoundException;
import com.hiberus.paymentinitiation.domain.model.Account;
import com.hiberus.paymentinitiation.domain.model.InstructedAmount;
import com.hiberus.paymentinitiation.domain.model.PaymentOrder;
import com.hiberus.paymentinitiation.domain.model.PaymentOrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RetrievePaymentOrderStatusServiceTest {

    @Mock
    private PaymentOrderRepositoryPort paymentOrderRepositoryPort;

    @Test
    void shouldRetrievePaymentOrderStatusWhenItExists() {
        final RetrievePaymentOrderStatusService service =
                new RetrievePaymentOrderStatusService(paymentOrderRepositoryPort);

        final PaymentOrder paymentOrder = PaymentOrder.createAccepted(
                "PO-12345678",
                "EXT-1",
                new Account("EC12DEBTOR"),
                new Account("EC98CREDITOR"),
                new InstructedAmount(new BigDecimal("150.75"), "USD"),
                "Factura 001-123",
                LocalDate.of(2026, 3, 23),
                Instant.parse("2026-03-23T18:00:00Z")
        );

        when(paymentOrderRepositoryPort.findById("PO-12345678"))
                .thenReturn(Optional.of(paymentOrder));

        final PaymentOrderStatusView result = service.retrieveStatusById("PO-12345678");

        assertThat(result.paymentOrderId()).isEqualTo("PO-12345678");
        assertThat(result.status()).isEqualTo(PaymentOrderStatus.ACCEPTED);
        assertThat(result.lastUpdatedAt()).isEqualTo(Instant.parse("2026-03-23T18:00:00Z"));
    }

    @Test
    void shouldThrowExceptionWhenPaymentOrderStatusDoesNotExist() {
        final RetrievePaymentOrderStatusService service =
                new RetrievePaymentOrderStatusService(paymentOrderRepositoryPort);

        when(paymentOrderRepositoryPort.findById("PO-99999999"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.retrieveStatusById("PO-99999999"))
                .isInstanceOf(PaymentOrderNotFoundException.class)
                .hasMessage("Payment order PO-99999999 was not found");
    }
}