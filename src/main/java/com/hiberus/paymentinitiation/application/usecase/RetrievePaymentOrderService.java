package com.hiberus.paymentinitiation.application.usecase;

import com.hiberus.paymentinitiation.application.port.in.RetrievePaymentOrderUseCase;
import com.hiberus.paymentinitiation.application.port.out.PaymentOrderRepositoryPort;
import com.hiberus.paymentinitiation.domain.exception.PaymentOrderNotFoundException;
import com.hiberus.paymentinitiation.domain.model.PaymentOrder;
import java.util.Objects;

public class RetrievePaymentOrderService implements RetrievePaymentOrderUseCase {

    private final PaymentOrderRepositoryPort paymentOrderRepositoryPort;

    public RetrievePaymentOrderService(final PaymentOrderRepositoryPort paymentOrderRepositoryPort) {
        this.paymentOrderRepositoryPort = Objects.requireNonNull(
                paymentOrderRepositoryPort,
                "paymentOrderRepositoryPort must not be null"
        );
    }

    @Override
    public PaymentOrder retrieveById(final String paymentOrderId) {
        return paymentOrderRepositoryPort.findById(paymentOrderId).orElseThrow(() -> new PaymentOrderNotFoundException(paymentOrderId));
    }
}