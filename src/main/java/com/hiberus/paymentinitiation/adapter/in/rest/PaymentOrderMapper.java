package com.hiberus.paymentinitiation.adapter.in.rest;

import com.hiberus.paymentinitiation.application.port.in.InitiatePaymentOrderUseCase.InitiatePaymentOrderCommand;
import com.hiberus.paymentinitiation.application.port.in.RetrievePaymentOrderStatusUseCase.PaymentOrderStatusView;
import com.hiberus.paymentinitiation.domain.model.Account;
import com.hiberus.paymentinitiation.domain.model.InstructedAmount;
import com.hiberus.paymentinitiation.domain.model.PaymentOrder;
import com.hiberus.paymentinitiation.generated.model.CreatePaymentOrderRequest;
import com.hiberus.paymentinitiation.generated.model.CreatePaymentOrderResponse;
import com.hiberus.paymentinitiation.generated.model.PaymentOrderStatusResponse;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Component
public class PaymentOrderMapper {

    public InitiatePaymentOrderCommand toCommand(final CreatePaymentOrderRequest request) {
        return new InitiatePaymentOrderCommand(
                request.getExternalReference(),
                new Account(request.getDebtorAccount().getIban()),
                new Account(request.getCreditorAccount().getIban()),
                new InstructedAmount(
                        BigDecimal.valueOf(request.getInstructedAmount().getAmount()),
                        request.getInstructedAmount().getCurrency()
                ),
                request.getRemittanceInformation(),
                request.getRequestedExecutionDate()
        );
    }

    public CreatePaymentOrderResponse toCreateResponse(final PaymentOrder paymentOrder) {
        final CreatePaymentOrderResponse response = new CreatePaymentOrderResponse();
        response.setPaymentOrderId(paymentOrder.getPaymentOrderId());
        response.setStatus(
//                CreatePaymentOrderResponse.StatusEnum.valueOf(paymentOrder.getStatus().name())
                com.hiberus.paymentinitiation.generated.model.PaymentOrderStatus.valueOf(paymentOrder.getStatus().name())
        );
        return response;
    }

    public com.hiberus.paymentinitiation.generated.model.PaymentOrder toResponse(final PaymentOrder paymentOrder) {
        final com.hiberus.paymentinitiation.generated.model.PaymentOrder response =
                new com.hiberus.paymentinitiation.generated.model.PaymentOrder();

        response.setPaymentOrderId(paymentOrder.getPaymentOrderId());
        response.setExternalReference(paymentOrder.getExternalReference());
        response.setDebtorAccount(toApiAccount(paymentOrder.getDebtorAccount()));
        response.setCreditorAccount(toApiAccount(paymentOrder.getCreditorAccount()));
        response.setInstructedAmount(toApiInstructedAmount(paymentOrder.getInstructedAmount()));
        response.setRemittanceInformation(paymentOrder.getRemittanceInformation());
        response.setRequestedExecutionDate(paymentOrder.getRequestedExecutionDate());
        response.setStatus(
                com.hiberus.paymentinitiation.generated.model.PaymentOrderStatus.
                        valueOf(paymentOrder.getStatus().name())
        );
        response.setCreatedAt(toOffsetDateTime(paymentOrder.getCreatedAt()));
        response.setLastUpdatedAt(toOffsetDateTime(paymentOrder.getLastUpdatedAt()));

        return response;
    }

    public PaymentOrderStatusResponse toStatusResponse(final PaymentOrderStatusView statusView) {
        final PaymentOrderStatusResponse response = new PaymentOrderStatusResponse();
        response.setPaymentOrderId(statusView.paymentOrderId());
        response.setStatus(
                com.hiberus.paymentinitiation.generated.model.PaymentOrderStatus.valueOf(statusView.status().name())
//                PaymentOrderStatusResponse.StatusEnum.valueOf(statusView.status().name())
        );
        response.setLastUpdatedAt(toOffsetDateTime(statusView.lastUpdatedAt()));
        return response;
    }

    private com.hiberus.paymentinitiation.generated.model.Account toApiAccount(final Account account) {
        final com.hiberus.paymentinitiation.generated.model.Account apiAccount =
                new com.hiberus.paymentinitiation.generated.model.Account();
        apiAccount.setIban(account.iban());
        return apiAccount;
    }

    private com.hiberus.paymentinitiation.generated.model.InstructedAmount toApiInstructedAmount(
            final InstructedAmount instructedAmount
    ) {
        final com.hiberus.paymentinitiation.generated.model.InstructedAmount apiAmount =
                new com.hiberus.paymentinitiation.generated.model.InstructedAmount();
        apiAmount.setAmount(instructedAmount.amount().doubleValue());
        apiAmount.setCurrency(instructedAmount.currency());
        return apiAmount;
    }

    private OffsetDateTime toOffsetDateTime(final Instant instant) {
        return OffsetDateTime.ofInstant(instant, ZoneOffset.UTC);
    }
}