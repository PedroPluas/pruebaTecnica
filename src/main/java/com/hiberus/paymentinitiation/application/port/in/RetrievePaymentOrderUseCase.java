package com.hiberus.paymentinitiation.application.port.in;

import com.hiberus.paymentinitiation.domain.model.PaymentOrder;

public interface RetrievePaymentOrderUseCase {

    PaymentOrder retrieveById(String paymentOrderId);
}