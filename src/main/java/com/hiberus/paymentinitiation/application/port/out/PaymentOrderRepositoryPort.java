package com.hiberus.paymentinitiation.application.port.out;

import com.hiberus.paymentinitiation.domain.model.PaymentOrder;
import java.util.Optional;

public interface PaymentOrderRepositoryPort {

    PaymentOrder save(PaymentOrder paymentOrder);

    Optional<PaymentOrder> findById(String paymentOrderId);
}