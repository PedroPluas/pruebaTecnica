package com.hiberus.paymentinitiation.adapter.out.persistence.inmemory;

import com.hiberus.paymentinitiation.application.port.out.PaymentOrderRepositoryPort;
import com.hiberus.paymentinitiation.domain.model.PaymentOrder;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryPaymentOrderRepositoryAdapter implements PaymentOrderRepositoryPort {

    private final Map<String, PaymentOrder> storage = new ConcurrentHashMap<>();

    @Override
    public PaymentOrder save(final PaymentOrder paymentOrder) {
        storage.put(paymentOrder.getPaymentOrderId(), paymentOrder);
        return paymentOrder;
    }

    @Override
    public Optional<PaymentOrder> findById(final String paymentOrderId) {
        return Optional.ofNullable(storage.get(paymentOrderId));
    }
}