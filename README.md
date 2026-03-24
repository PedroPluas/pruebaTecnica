# Payment Initiation Service

Microservicio REST alineado a **BIAN Payment Initiation / PaymentOrder**, construido como migracion de un servicio legado SOAP de ordenes de pago.

## Alcance

Se tomo como base el WSDL legado unicamente para analisis funcional y se implemento una API REST con enfoque **contract-first** usando **OpenAPI 3.0**, **Spring Boot 3**, **WebFlux** y **arquitectura hexagonal**.

## Endpoints

- `POST /payment-initiation/payment-orders`
- `GET /payment-initiation/payment-orders/{paymentOrderId}`
- `GET /payment-initiation/payment-orders/{paymentOrderId}/status`

## Stack

- Java 21
- Spring Boot 3
- Spring WebFlux
- OpenAPI Generator
- Maven
- JUnit 5
- AssertJ
- Mockito
- WebTestClient
- JaCoCo
- Checkstyle
- SpotBugs
- Docker
- Docker Compose

## Estructura

- `src/main/resources/openapi/`: contrato OpenAPI
- `domain/`: modelo de dominio
- `application/`: puertos y casos de uso
- `adapter/`: REST y persistencia en memoria
- `config/`: wiring de beans
- `ai/`: evidencia de uso de IA

## Ejecucion local

### 1. Validacion completa

```bash
mvn verify
```

### 2. Levantar la aplicacion

```bash
mvn spring-boot:run
```

La aplicacion queda disponible en:

```text
http://localhost:8080
```

## Ejecucion con Docker

### Build y arranque

```bash
docker compose up --build
```

La aplicacion queda disponible en:

```text
http://localhost:8080
```

## Como verificar que funciona

### Healthcheck

```bash
curl http://localhost:8080/actuator/health
```

### Crear orden

```bash
curl -X POST http://localhost:8080/payment-initiation/payment-orders \
  -H "Content-Type: application/json" \
  -d '{
    "externalReference": "EXT-1",
    "debtorAccount": { "iban": "EC12DEBTOR" },
    "creditorAccount": { "iban": "EC98CREDITOR" },
    "instructedAmount": { "amount": 150.75, "currency": "USD" },
    "remittanceInformation": "Factura 001-123",
    "requestedExecutionDate": "2026-12-31"
  }'
```

### Obtener orden

```bash
curl http://localhost:8080/payment-initiation/payment-orders/{paymentOrderId}
```

### Obtener estado

```bash
curl http://localhost:8080/payment-initiation/payment-orders/{paymentOrderId}/status
```

## Evidencia recomendada en imagenes

- `mvn verify` terminado con exito
![img.png](img.png)
---
- `docker compose up --build` 
![img_1.png](img_1.png)
---
- `POST /payment-initiation/payment-orders`
![img_2.png](img_2.png)
---
- `GET /payment-initiation/payment-orders/{id}` 
![img_3.png](img_3.png)
---
- `GET /payment-initiation/payment-orders/{id}/status` 
![img_4.png](img_4.png)


## Validacion de calidad

El comando:

```bash
mvn verify
```

valida:

- generacion OpenAPI
- compilacion
- pruebas unitarias
- pruebas de integracion
- JaCoCo
- Checkstyle
- SpotBugs

## Uso de IA

La evidencia del uso asistido de IA se encuentra en la carpeta:

```text
ai/
```

Incluye:

- `prompts.md`
- `decisions.md`
- `generations/`
