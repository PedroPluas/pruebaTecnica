package com.hiberus.paymentinitiation.application.usecase;

import com.hiberus.paymentinitiation.application.port.in.RetrievePaymentOrderStatusUseCase;
import com.hiberus.paymentinitiation.application.port.out.PaymentOrderRepositoryPort;
import com.hiberus.paymentinitiation.domain.exception.PaymentOrderNotFoundException;
import com.hiberus.paymentinitiation.domain.model.PaymentOrder;
import java.util.Objects;

public class RetrievePaymentOrderStatusService implements RetrievePaymentOrderStatusUseCase {

    private final PaymentOrderRepositoryPort paymentOrderRepositoryPort;

    public RetrievePaymentOrderStatusService(final PaymentOrderRepositoryPort paymentOrderRepositoryPort) {
        this.paymentOrderRepositoryPort = Objects.requireNonNull(
                paymentOrderRepositoryPort,
                "paymentOrderRepositoryPort must not be null"
        );
    }

    @Override
    public PaymentOrderStatusView retrieveStatusById(final String paymentOrderId) {
        final PaymentOrder paymentOrder = paymentOrderRepositoryPort.findById(
                paymentOrderId).orElseThrow(() -> new PaymentOrderNotFoundException(paymentOrderId));

        return new PaymentOrderStatusView(
                paymentOrder.getPaymentOrderId(),
                paymentOrder.getStatus(),
                paymentOrder.getLastUpdatedAt()
        );
    }
}