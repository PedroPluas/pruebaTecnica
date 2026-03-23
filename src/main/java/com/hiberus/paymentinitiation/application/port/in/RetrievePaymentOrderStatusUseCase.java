package com.hiberus.paymentinitiation.application.port.in;

import com.hiberus.paymentinitiation.domain.model.PaymentOrderStatus;
import java.time.Instant;

public interface RetrievePaymentOrderStatusUseCase {

    PaymentOrderStatusView retrieveStatusById(String paymentOrderId);

    record PaymentOrderStatusView(
            String paymentOrderId,
            PaymentOrderStatus status,
            Instant lastUpdatedAt
    ) {
    }
}