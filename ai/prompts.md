# Registro de Prompts

## Prompt 01 - Resumen del WSDL y samples
**Objetivo**  
Entender qué operaciones funcionales expone el legado SOAP y qué campos contiene.

**Prompt**  
"Analiza este WSDL y estos XML de ejemplo. Resume las operaciones disponibles, los campos de request y response, y los estados observados."

**Resumen de la respuesta**  
La IA identificó dos capacidades principales:
- envío o creación de orden de pago
- consulta de estado de orden de pago

También extrajo los campos:
- `externalId`
- `debtorIban`
- `creditorIban`
- `amount`
- `currency`
- `remittanceInfo`
- `requestedExecutionDate`
- `paymentOrderId`
- `status`
- `lastUpdate`

Se observaron los estados `ACCEPTED` y `SETTLED`.

**Artefacto o decisión derivada**  
Se creó:
- `ai/generations/01-wsdl-analysis.md`

**Validación/corrección humana**  
Se verificó manualmente que el legado no mostraba una operación explícita para recuperar la orden completa, solo alta y consulta de estado.

---

## Prompt 02 - Mapeo SOAP a REST alineado a BIAN
**Objetivo**  
Definir cómo traducir el legado SOAP a un contrato REST coherente con BIAN.

**Prompt**  
"Propón un mapeo SOAP → REST para este caso, alineado a BIAN Payment Initiation / PaymentOrder, incluyendo endpoints, nombres de campos y payloads."

**Resumen de la respuesta**  
La IA propuso:
- `POST /payment-initiation/payment-orders`
- `GET /payment-initiation/payment-orders/{paymentOrderId}`
- `GET /payment-initiation/payment-orders/{paymentOrderId}/status`

También sugirió:
- `externalId` → `externalReference`
- `debtorIban` → `debtorAccount.iban`
- `creditorIban` → `creditorAccount.iban`
- `amount` + `currency` → `instructedAmount`

**Artefacto o decisión derivada**  
Se creó:
- `ai/generations/02-rest-mapping.md`

**Validación/corrección humana**  
Se contrastó la propuesta con la colección Postman para asegurar compatibilidad con la validación esperada.

---