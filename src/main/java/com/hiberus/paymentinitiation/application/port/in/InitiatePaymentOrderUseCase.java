package com.hiberus.paymentinitiation.application.port.in;

import com.hiberus.paymentinitiation.domain.model.Account;
import com.hiberus.paymentinitiation.domain.model.InstructedAmount;
import com.hiberus.paymentinitiation.domain.model.PaymentOrder;
import java.time.LocalDate;

public interface InitiatePaymentOrderUseCase {

    PaymentOrder initiate(InitiatePaymentOrderCommand command);

    record InitiatePaymentOrderCommand(
            String externalReference,
            Account debtorAccount,
            Account creditorAccount,
            InstructedAmount instructedAmount,
            String remittanceInformation,
            LocalDate requestedExecutionDate
    ) {
    }
}