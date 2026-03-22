# WSDL Analysis - Payment Order Legacy Service

## Objetivo
Analizar el servicio legado SOAP para identificar:
- operaciones disponibles
- campos del request y response
- estados observables
- insumos para el mapeo hacia REST alineado a BIAN

## Fuente analizada
- `PaymentOrderService.wsdl`
- `SubmitPaymentOrderRequest.xml`
- `SubmitPaymentOrderResponse.xml`
- `GetPaymentOrderStatusRequest.xml`
- `GetPaymentOrderStatusResponse.xml`

## Conclusión general
El legado expone un servicio SOAP centrado en órdenes de pago. A nivel funcional, las capacidades mínimas identificadas son:
1. crear o enviar una orden de pago
2. consultar el estado de una orden de pago existente

Estas capacidades se alinean razonablemente con el dominio BIAN `Payment Initiation` y el BQ `PaymentOrder`.

---

## Operación 1. SubmitPaymentOrder

### Request identificado
Campos observados:
- `externalId`
- `debtorIban`
- `creditorIban`
- `amount`
- `currency`
- `remittanceInfo`
- `requestedExecutionDate`

### Interpretación funcional
La operación permite iniciar o registrar una orden de pago proporcionando:
- una referencia externa del cliente o sistema origen
- cuenta origen
- cuenta destino
- importe
- moneda
- información de remesa o concepto
- fecha solicitada de ejecución

### Response identificado
Campos observados:
- `paymentOrderId`
- `status`

### Interpretación funcional
Al procesar la solicitud, el sistema genera o devuelve un identificador interno de la orden y un estado inicial.

### Estado observado en sample
- `ACCEPTED`

---

## Operación 2. GetPaymentOrderStatus

### Request identificado
Campos observados:
- `paymentOrderId`

### Interpretación funcional
La operación consulta el estado de una orden de pago existente a partir de su identificador.

### Response identificado
Campos observados:
- `paymentOrderId`
- `status`
- `lastUpdate`

### Interpretación funcional
El sistema responde con el identificador de la orden, su estado actual y la última fecha/hora de actualización.

### Estado observado en sample
- `SETTLED`

---

## Campos funcionales identificados

### Identificación y trazabilidad
- `externalId`
- `paymentOrderId`

### Datos de cuentas
- `debtorIban`
- `creditorIban`

### Datos monetarios
- `amount`
- `currency`

### Datos descriptivos y operativos
- `remittanceInfo`
- `requestedExecutionDate`

### Estado y seguimiento
- `status`
- `lastUpdate`

---

## Estados observados
A partir de los XML entregados, los estados confirmados son:
- `ACCEPTED`
- `SETTLED`

No se infieren otros estados como definitivos porque no aparecen en los samples proporcionados.

---

## Hallazgos clave para la migración REST

### 1. El servicio legado cubre un flujo mínimo de payment order
El flujo observado es:
1. envío o creación de orden
2. recepción de identificador y estado inicial
3. consulta posterior del estado

### 2. La semántica funcional es compatible con un recurso REST
La orden de pago puede modelarse como un recurso REST `payment-order` con:
- creación
- recuperación completa
- recuperación de estado

### 3. El WSDL sirve como insumo semántico, no como contrato final
El contrato expuesto hacia consumidores nuevos no debe replicar SOAP. Debe reinterpretarse como un contrato REST alineado al ejercicio.

---

## Supuestos iniciales derivados del análisis
1. `paymentOrderId` será el identificador principal del recurso REST.
2. `externalId` representa una referencia de negocio externa y no necesariamente el identificador técnico principal.
3. `status` es parte esencial del estado del agregado `PaymentOrder`.
4. `lastUpdate` se mapeará a una propiedad REST más expresiva.
5. El endpoint de recuperación completa no existe explícitamente en los samples SOAP, por lo que deberá diseñarse como parte del nuevo contrato REST.

---

## Riesgos o ambigüedades detectadas
1. No se observan reglas de validación formales para IBAN.
2. No se observan catálogos completos de estados.
3. No se visualiza una operación SOAP explícita para recuperar la orden completa, solo para consultar estado.
4. El WSDL no debe asumirse como contrato a exponer, solo como base de análisis funcional.

---

## Decisión derivada
La migración continuará con:
- mapeo SOAP → REST
- contrato OpenAPI 3.0
- recurso principal `PaymentOrder`
- endpoints REST alineados a `Payment Initiation / PaymentOrder`