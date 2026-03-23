package com.hiberus.paymentinitiation.config;

import com.hiberus.paymentinitiation.adapter.out.persistence.inmemory.InMemoryPaymentOrderRepositoryAdapter;
import com.hiberus.paymentinitiation.application.port.in.InitiatePaymentOrderUseCase;
import com.hiberus.paymentinitiation.application.port.in.RetrievePaymentOrderStatusUseCase;
import com.hiberus.paymentinitiation.application.port.in.RetrievePaymentOrderUseCase;
import com.hiberus.paymentinitiation.application.port.out.PaymentOrderRepositoryPort;
import com.hiberus.paymentinitiation.application.usecase.InitiatePaymentOrderService;
import com.hiberus.paymentinitiation.application.usecase.RetrievePaymentOrderService;
import com.hiberus.paymentinitiation.application.usecase.RetrievePaymentOrderStatusService;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public PaymentOrderRepositoryPort paymentOrderRepositoryPort() {
        return new InMemoryPaymentOrderRepositoryAdapter();
    }

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public InitiatePaymentOrderUseCase initiatePaymentOrderUseCase(
            final PaymentOrderRepositoryPort paymentOrderRepositoryPort,
            final Clock clock
    ) {
        return new InitiatePaymentOrderService(paymentOrderRepositoryPort, clock);
    }

    @Bean
    public RetrievePaymentOrderUseCase retrievePaymentOrderUseCase(
            final PaymentOrderRepositoryPort paymentOrderRepositoryPort
    ) {
        return new RetrievePaymentOrderService(paymentOrderRepositoryPort);
    }

    @Bean
    public RetrievePaymentOrderStatusUseCase retrievePaymentOrderStatusUseCase(
            final PaymentOrderRepositoryPort paymentOrderRepositoryPort
    ) {
        return new RetrievePaymentOrderStatusService(paymentOrderRepositoryPort);
    }
}