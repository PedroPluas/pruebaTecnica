package com.hiberus.paymentinitiation.integration.rest;

import com.hiberus.paymentinitiation.generated.model.CreatePaymentOrderResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class PaymentOrderControllerIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void shouldCreatePaymentOrderAndReturn201() {
        final String requestBody = """
                {
                  "externalReference": "EXT-1",
                  "debtorAccount": {
                    "iban": "EC12DEBTOR"
                  },
                  "creditorAccount": {
                    "iban": "EC98CREDITOR"
                  },
                  "instructedAmount": {
                    "amount": 150.75,
                    "currency": "USD"
                  },
                  "remittanceInformation": "Factura 001-123",
                  "requestedExecutionDate": "2026-12-31"
                }
                """;

        webTestClient.post()
                .uri("/payment-initiation/payment-orders")
                .bodyValue(requestBody)
                .header("Content-Type", "application/json")
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.paymentOrderId").isNotEmpty()
                .jsonPath("$.status").isEqualTo("ACCEPTED");
    }

    @Test
    void shouldCreateAndRetrievePaymentOrderById() {
        final String requestBody = """
                {
                  "externalReference": "EXT-2",
                  "debtorAccount": {
                    "iban": "EC12DEBTOR"
                  },
                  "creditorAccount": {
                    "iban": "EC98CREDITOR"
                  },
                  "instructedAmount": {
                    "amount": 250.50,
                    "currency": "USD"
                  },
                  "remittanceInformation": "Factura 002-456",
                  "requestedExecutionDate": "2026-12-31"
                }
                """;

        final CreatePaymentOrderResponse createResponse = webTestClient.post()
                .uri("/payment-initiation/payment-orders")
                .bodyValue(requestBody)
                .header("Content-Type", "application/json")
                .exchange()
                .expectStatus().isCreated()
                .expectBody(CreatePaymentOrderResponse.class)
                .returnResult()
                .getResponseBody();

        assertThat(createResponse).isNotNull();
        final String paymentOrderId = createResponse.getPaymentOrderId();

        webTestClient.get()
                .uri("/payment-initiation/payment-orders/{paymentOrderId}", paymentOrderId)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.paymentOrderId").isEqualTo(paymentOrderId)
                .jsonPath("$.externalReference").isEqualTo("EXT-2")
                .jsonPath("$.debtorAccount.iban").isEqualTo("EC12DEBTOR")
                .jsonPath("$.creditorAccount.iban").isEqualTo("EC98CREDITOR")
                .jsonPath("$.instructedAmount.amount").isEqualTo(250.50)
                .jsonPath("$.instructedAmount.currency").isEqualTo("USD")
                .jsonPath("$.remittanceInformation").isEqualTo("Factura 002-456")
                .jsonPath("$.status").isEqualTo("ACCEPTED")
                .jsonPath("$.createdAt").isNotEmpty()
                .jsonPath("$.lastUpdatedAt").isNotEmpty();
    }

    @Test
    void shouldCreateAndRetrievePaymentOrderStatus() {
        final String requestBody = """
                {
                  "externalReference": "EXT-3",
                  "debtorAccount": {
                    "iban": "EC12DEBTOR"
                  },
                  "creditorAccount": {
                    "iban": "EC98CREDITOR"
                  },
                  "instructedAmount": {
                    "amount": 300.00,
                    "currency": "USD"
                  },
                  "remittanceInformation": "Factura 003-789",
                  "requestedExecutionDate": "2026-12-31"
                }
                """;

        final CreatePaymentOrderResponse createResponse = webTestClient.post()
                .uri("/payment-initiation/payment-orders")
                .bodyValue(requestBody)
                .header("Content-Type", "application/json")
                .exchange()
                .expectStatus().isCreated()
                .expectBody(CreatePaymentOrderResponse.class)
                .returnResult()
                .getResponseBody();

        assertThat(createResponse).isNotNull();
        final String paymentOrderId = createResponse.getPaymentOrderId();

        webTestClient.get()
                .uri("/payment-initiation/payment-orders/{paymentOrderId}/status", paymentOrderId)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.paymentOrderId").isEqualTo(paymentOrderId)
                .jsonPath("$.status").isEqualTo("ACCEPTED")
                .jsonPath("$.lastUpdatedAt").isNotEmpty();
    }

    @Test
    void shouldReturn422WhenRequestedExecutionDateIsInThePast() {
        final String requestBody = """
                {
                  "externalReference": "EXT-4",
                  "debtorAccount": {
                    "iban": "EC12DEBTOR"
                  },
                  "creditorAccount": {
                    "iban": "EC98CREDITOR"
                  },
                  "instructedAmount": {
                    "amount": 100.00,
                    "currency": "USD"
                  },
                  "remittanceInformation": "Factura 004-000",
                  "requestedExecutionDate": "2024-01-01"
                }
                """;

        webTestClient.post()
                .uri("/payment-initiation/payment-orders")
                .bodyValue(requestBody)
                .header("Content-Type", "application/json")
                .exchange()
                .expectStatus().isEqualTo(422)
                .expectBody()
                .jsonPath("$.title").isEqualTo("Unprocessable Entity")
                .jsonPath("$.status").isEqualTo(422)
                .jsonPath("$.detail").isEqualTo("requestedExecutionDate must not be in the past");
    }
}