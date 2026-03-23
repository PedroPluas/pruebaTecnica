# 03 - Hexagonal Structure

Estructura de carpetas y archivos propuesta por la AI 

```text
payment-initiation-service/
├─ checkstyle/
│  └─ checkstyle.xml
│
├─ src/
│  ├─ main/
│  │  ├─ java/
│  │  │  └─ com/service/paymentinitiation/
│  │  │     ├─ PaymentInitiationApplication.java
│  │  │     │
│  │  │     ├─ domain/
│  │  │     │  ├─ model/
│  │  │     │  │  ├─ PaymentOrder.java
│  │  │     │  │  ├─ Account.java
│  │  │     │  │  ├─ InstructedAmount.java
│  │  │     │  │  └─ PaymentOrderStatus.java
│  │  │     │  ├─ exception/
│  │  │     │  │  ├─ PaymentOrderNotFoundException.java
│  │  │     │  │  └─ BusinessValidationException.java
│  │  │     │  └─ service/
│  │  │     │     └─ PaymentOrderDomainService.java
│  │  │     │
│  │  │     ├─ application/
│  │  │     │  ├─ port/
│  │  │     │  │  ├─ in/
│  │  │     │  │  │  ├─ InitiatePaymentOrderUseCase.java
│  │  │     │  │  │  ├─ RetrievePaymentOrderUseCase.java
│  │  │     │  │  │  └─ RetrievePaymentOrderStatusUseCase.java
│  │  │     │  │  └─ out/
│  │  │     │  │     └─ PaymentOrderRepositoryPort.java
│  │  │     │  └─ usecase/
│  │  │     │     ├─ InitiatePaymentOrderService.java
│  │  │     │     ├─ RetrievePaymentOrderService.java
│  │  │     │     └─ RetrievePaymentOrderStatusService.java
│  │  │     │
│  │  │     ├─ adapter/
│  │  │     │  ├─ in/
│  │  │     │  │  └─ rest/
│  │  │     │  │     ├─ PaymentOrderController.java
│  │  │     │  │     ├─ PaymentOrderMapper.java
│  │  │     │  │     └─ GlobalExceptionHandler.java
│  │  │     │  └─ out/
│  │  │     │     └─ persistence/
│  │  │     │        └─ inmemory/
│  │  │     │           └─ InMemoryPaymentOrderRepositoryAdapter.java
│  │  │     │
│  │  │     ├─ config/
│  │  │     │  └─ BeanConfiguration.java
│  │  │     │
│  │  │     └─ generated/
│  │  │        ├─ api/
│  │  │        ├─ model/
│  │  │        └─ invoker/
│  │  │
│  │  └─ resources/
│  │     ├─ application.yml
│  │     └─ openapi/
│  │        └─ payment-initiation-api.yaml
│  │
│  └─ test/
│     └─ java/
│        └─ com/service/paymentinitiation/
│           ├─ unit/
│           │  ├─ domain/
│           │  ├─ application/
│           │  └─ adapter/
│           └─ integration/
│              └─ rest/
│
├─ Dockerfile
├─ docker-compose.yml
├─ pom.xml
├─ README.md
└─ .gitignore
```
