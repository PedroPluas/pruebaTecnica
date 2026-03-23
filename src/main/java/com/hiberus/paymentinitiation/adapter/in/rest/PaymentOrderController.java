package com.hiberus.paymentinitiation.adapter.in.rest;

import com.hiberus.paymentinitiation.application.port.in.InitiatePaymentOrderUseCase;
import com.hiberus.paymentinitiation.application.port.in.RetrievePaymentOrderStatusUseCase;
import com.hiberus.paymentinitiation.application.port.in.RetrievePaymentOrderUseCase;
import com.hiberus.paymentinitiation.generated.api.PaymentOrdersApi;
import com.hiberus.paymentinitiation.generated.model.CreatePaymentOrderRequest;
import com.hiberus.paymentinitiation.generated.model.CreatePaymentOrderResponse;
import com.hiberus.paymentinitiation.generated.model.PaymentOrderStatusResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class PaymentOrderController implements PaymentOrdersApi {

    private final InitiatePaymentOrderUseCase initiatePaymentOrderUseCase;
    private final RetrievePaymentOrderUseCase retrievePaymentOrderUseCase;
    private final RetrievePaymentOrderStatusUseCase retrievePaymentOrderStatusUseCase;
    private final PaymentOrderMapper paymentOrderMapper;

    public PaymentOrderController(
            final InitiatePaymentOrderUseCase initiatePaymentOrderUseCase,
            final RetrievePaymentOrderUseCase retrievePaymentOrderUseCase,
            final RetrievePaymentOrderStatusUseCase retrievePaymentOrderStatusUseCase,
            final PaymentOrderMapper paymentOrderMapper
    ) {
        this.initiatePaymentOrderUseCase = initiatePaymentOrderUseCase;
        this.retrievePaymentOrderUseCase = retrievePaymentOrderUseCase;
        this.retrievePaymentOrderStatusUseCase = retrievePaymentOrderStatusUseCase;
        this.paymentOrderMapper = paymentOrderMapper;
    }

    @Override
    public Mono<ResponseEntity<CreatePaymentOrderResponse>> initiatePaymentOrder(
            final Mono<CreatePaymentOrderRequest> createPaymentOrderRequest,
            final ServerWebExchange exchange
    ) {
        return createPaymentOrderRequest.
                map(paymentOrderMapper::toCommand).
                map(initiatePaymentOrderUseCase::initiate).
                map(paymentOrderMapper::toCreateResponse).
                map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response));
    }

    @Override
    public Mono<ResponseEntity<com.hiberus.paymentinitiation.generated.model.PaymentOrder>> retrievePaymentOrder(
            final String paymentOrderId,
            final ServerWebExchange exchange
    ) {
        return Mono.fromSupplier(() -> retrievePaymentOrderUseCase.retrieveById(paymentOrderId)).
                map(paymentOrderMapper::toResponse).
                map(ResponseEntity::ok);
    }

    @Override
    public Mono<ResponseEntity<PaymentOrderStatusResponse>> retrievePaymentOrderStatus(
            final String paymentOrderId,
            final ServerWebExchange exchange
    ) {
        return Mono.fromSupplier(() -> retrievePaymentOrderStatusUseCase.retrieveStatusById(paymentOrderId)).
                map(paymentOrderMapper::toStatusResponse).
                map(ResponseEntity::ok);
    }
}