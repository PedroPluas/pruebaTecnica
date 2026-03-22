# REST Mapping - Legacy SOAP to BIAN-aligned REST

## Objetivo
Transformar el entendimiento funcional del legado SOAP en un contrato REST alineado con:
- BIAN Service Domain: `Payment Initiation`
- Behavior Qualifier: `PaymentOrder`

## Referencias usadas
- WSDL y samples XML del servicio legado
- colección `postman_collection.json`
- lineamientos del enunciado técnico

---

## Recurso REST principal
Se propone modelar la orden de pago como un recurso REST:

`payment-order`

Bajo el contexto del dominio:

`/payment-initiation/payment-orders`

---

## Endpoints REST propuestos

### 1. Initiate PaymentOrder
`POST /payment-initiation/payment-orders`

**Propósito**  
Crear o iniciar una nueva orden de pago.

### 2. Retrieve PaymentOrder
`GET /payment-initiation/payment-orders/{paymentOrderId}`

**Propósito**  
Recuperar la representación completa de una orden de pago.

### 3. Retrieve PaymentOrder Status
`GET /payment-initiation/payment-orders/{paymentOrderId}/status`

**Propósito**  
Recuperar únicamente el estado actual de una orden de pago.

---

## Mapeo de campos SOAP → REST

| SOAP legado | REST objetivo | Comentario |
|---|---|---|
| `externalId` | `externalReference` | cambio de naming según Postman |
| `debtorIban` | `debtorAccount.iban` | cuenta origen como objeto |
| `creditorIban` | `creditorAccount.iban` | cuenta destino como objeto |
| `amount` | `instructedAmount.amount` | agrupado con currency |
| `currency` | `instructedAmount.currency` | agrupado con amount |
| `remittanceInfo` | `remittanceInformation` | nombre más descriptivo |
| `requestedExecutionDate` | `requestedExecutionDate` | se conserva |
| `paymentOrderId` | `paymentOrderId` | se conserva |
| `status` | `status` | se conserva |
| `lastUpdate` | `lastUpdatedAt` | ajuste a convención REST más clara |

---
