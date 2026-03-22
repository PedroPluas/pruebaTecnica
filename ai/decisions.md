# Decisions

## Proyecto
Migración de un servicio legado SOAP de órdenes de pago hacia un microservicio REST alineado a BIAN.

## Decisión 1. Usar el WSDL solo como fuente de análisis
**Decisión**  
El archivo `PaymentOrderService.wsdl` y los XML de ejemplo se utilizarán únicamente para comprender operaciones, campos, estados y semántica funcional del servicio legado.

**Justificación**  
El enunciado indica explícitamente que el WSDL se usa solo para análisis y que el entregable final debe ser un servicio REST con OpenAPI 3.0.

**Impacto**
- No se expondrá SOAP.
- No se generarán endpoints SOAP.
- El contrato final será REST y contract-first.

---

## Decisión 2. Adoptar BIAN Service Domain `Payment Initiation` y Behavior Qualifier `PaymentOrder`
**Decisión**  
La API se modelará bajo el dominio BIAN `Payment Initiation` y el BQ `PaymentOrder`.

**Justificación**  
Es el alineamiento pedido por la prueba técnica.

**Impacto**  
Los endpoints del servicio serán:
- `POST /payment-initiation/payment-orders`
- `GET /payment-initiation/payment-orders/{paymentOrderId}`
- `GET /payment-initiation/payment-orders/{paymentOrderId}/status`

---

## Decisión 3. Tomar Postman como referencia del contrato REST objetivo
**Decisión**  
La colección Postman se tomará como referencia práctica para el diseño del contrato REST esperado.

**Justificación**  
La colección ya define la estructura mínima de recursos y payloads REST que deben poder validarse localmente.

**Impacto**  
Se prioriza compatibilidad con:
- nombres de endpoints
- estructura del request de creación
- path variables esperadas

---

## Decisión 4. Mapear `externalId` a `externalReference`
**Decisión**  
El campo legado SOAP `externalId` será expuesto en REST como `externalReference`.

**Justificación**  
El sample SOAP usa `externalId`, pero la colección Postman usa `externalReference`. Se adopta la nomenclatura REST esperada por la validación.

**Impacto**  
Habrá una transformación explícita entre contrato legado analizado y contrato REST final.

---

## Decisión 5. Modelar cuentas como objetos
**Decisión**  
Los campos `debtorIban` y `creditorIban` se modelarán en REST como:
- `debtorAccount.iban`
- `creditorAccount.iban`

**Justificación**  
La colección Postman ya representa ambas cuentas como objetos, lo que además mejora extensibilidad futura.

**Impacto**  
El dominio y los DTOs tendrán objetos `Account` en lugar de strings planos para las cuentas del contrato REST.

---

## Decisión 6. Modelar monto y moneda como un value object
**Decisión**  
Los campos SOAP `amount` y `currency` se agruparán en REST como `instructedAmount.amount` y `instructedAmount.currency`.

**Justificación**  
La colección Postman utiliza esta estructura y es una representación más limpia para el dominio.

**Impacto**  
Se creará un value object tipo `Money` o equivalente para reflejar el importe instruido.

---

## Decisión 7. Renombrar `remittanceInfo` a `remittanceInformation`
**Decisión**  
El campo legado `remittanceInfo` se expondrá como `remittanceInformation`.

**Justificación**  
El nombre del payload REST esperado en Postman usa `remittanceInformation`, que resulta más descriptivo y consistente.

**Impacto**  
Se documentará el cambio como parte del mapeo SOAP → REST.

---

## Decisión 8. Renombrar `lastUpdate` a `lastUpdatedAt`
**Decisión**  
El campo SOAP `lastUpdate` se representará en REST como `lastUpdatedAt`.

**Justificación**  
El nombre REST propuesto es más expresivo y consistente con convenciones modernas de timestamps.

**Impacto**  
El endpoint de status devolverá:
- `paymentOrderId`
- `status`
- `lastUpdatedAt`

---

## Decisión 9. Mantener un modelo de dominio mínimo pero limpio
**Decisión**  
Se implementará un modelo de dominio pequeño, enfocado en cubrir la prueba con claridad arquitectónica.

**Entidad principal propuesta**
- `paymentOrderId`
- `externalReference`
- `debtorAccount`
- `creditorAccount`
- `instructedAmount`
- `remittanceInformation`
- `requestedExecutionDate`
- `status`
- `createdAt`
- `lastUpdatedAt`

**Justificación**  
El ejercicio dura 3 días y prioriza velocidad, claridad y calidad de implementación.

**Impacto**  
Se evita sobreingeniería y se mantiene trazabilidad clara entre request, dominio y response.

---

## Decisión 10. Empezar con persistencia en memoria
**Decisión**  
La primera implementación utilizará un repositorio en memoria.

**Justificación**  
Permite concentrar tiempo en:
- contrato OpenAPI
- arquitectura hexagonal
- pruebas
- calidad
- Docker
- documentación

Además, R2DBC + Postgres + Testcontainers está marcado como opcional en la prueba.

**Impacto**  
La solución será simple, ejecutable y fácil de validar dentro del tiempo estimado.

---

## Decisión 11. Implementar contract-first real
**Decisión**  
El contrato OpenAPI se definirá antes de la implementación y se usará `openapi-generator` para generar interfaces/DTOs.

**Justificación**  
Es un requisito mandatorio de la prueba.

**Impacto**  
Los controladores implementarán interfaces generadas desde `openapi.yaml`, evitando divergencia entre contrato e implementación.

---

## Decisión 12. Usar arquitectura hexagonal
**Decisión**  
La solución seguirá una estructura con:
- dominio
- aplicación
- puertos de entrada
- puertos de salida
- adaptadores
- configuración

**Justificación**  
Es un requisito explícito de la prueba y facilita separación de responsabilidades.

**Impacto**  
La lógica de negocio no dependerá directamente de framework ni de infraestructura.

---

## Decisión 13. Estados observados inicialmente
**Decisión**  
Los estados confirmados por los samples son:
- `ACCEPTED`
- `SETTLED`

**Justificación**  
Son los únicos estados visibles en los XML entregados.

**Impacto**  
El contrato inicial y los tests se basarán en estos estados. Cualquier estado adicional deberá documentarse como extensión del modelo y no como inferencia directa del legado.

--# Decisions Log

## Proyecto
Migración de un servicio legado SOAP de órdenes de pago hacia un microservicio REST alineado a BIAN.

## Decisión 1. Usar el WSDL solo como fuente de análisis
**Decisión**  
El archivo `PaymentOrderService.wsdl` y los XML de ejemplo se utilizarán únicamente para comprender operaciones, campos, estados y semántica funcional del servicio legado.

**Justificación**  
El enunciado indica explícitamente que el WSDL se usa solo para análisis y que el entregable final debe ser un servicio REST con OpenAPI 3.0.

**Impacto**
- No se expondrá SOAP.
- No se generarán endpoints SOAP.
- El contrato final será REST y contract-first.

---

## Decisión 2. Adoptar BIAN Service Domain `Payment Initiation` y Behavior Qualifier `PaymentOrder`
**Decisión**  
La API se modelará bajo el dominio BIAN `Payment Initiation` y el BQ `PaymentOrder`.

**Justificación**  
Es el alineamiento pedido por la prueba técnica.

**Impacto**  
Los endpoints del servicio serán:
- `POST /payment-initiation/payment-orders`
- `GET /payment-initiation/payment-orders/{paymentOrderId}`
- `GET /payment-initiation/payment-orders/{paymentOrderId}/status`

---

## Decisión 3. Tomar Postman como referencia del contrato REST objetivo
**Decisión**  
La colección Postman se tomará como referencia práctica para el diseño del contrato REST esperado.

**Justificación**  
La colección ya define la estructura mínima de recursos y payloads REST que deben poder validarse localmente.

**Impacto**  
Se prioriza compatibilidad con:
- nombres de endpoints
- estructura del request de creación
- path variables esperadas

---

## Decisión 14. Registrar evidencia real de uso de IA
**Decisión**  
La carpeta `ai/` se llenará progresivamente con prompts, resúmenes, borradores y correcciones manuales reales.

**Justificación**  
La prueba pide explícitamente evidencias de IA con prompts, respuestas resumidas, generaciones y validación humana.

**Impacto**  
No se documentará uso ficticio de IA. Cada archivo reflejará una actividad real del desarrollo.

---

