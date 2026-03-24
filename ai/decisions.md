# Decisions

## Proyecto
Migración de un servicio legado SOAP de órdenes de pago hacia un microservicio REST alineado a BIAN.

## Decisión 1. Usar el WSDL solo como fuente de análisis
**Decisión**  
El archivo `PaymentOrderService.wsdl` y los XML de ejemplo se utilizarán únicamente para comprender operaciones, campos,
estados y semántica funcional del servicio legado.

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
El contrato inicial y los tests se basarán en estos estados. Cualquier estado adicional deberá documentarse como extensión 
del modelo y no como inferencia directa del legado.

---

## Decisión 14. Registrar evidencia real de uso de IA
**Decisión**  
La carpeta `ai/` se llenará progresivamente con prompts, resúmenes, borradores y correcciones manuales reales.

**Justificación**  
La prueba pide explícitamente evidencias de IA con prompts, respuestas resumidas, generaciones y validación humana.

**Impacto**  
No se documentará uso ficticio de IA. Cada archivo reflejará una actividad real del desarrollo.

---

## Decisión 15. Corregir la configuración inicial de Checkstyle
**Decisión**  
Se corrigió la configuración inicial de Checkstyle para permitir que el ciclo Maven alcanzara correctamente la fase de generación de fuentes OpenAPI.

**Justificación**  
Durante la primera ejecución de `mvn clean generate-sources`, el build falló porque `LineLength` estaba declarado como hijo de `TreeWalker`, lo cual no es válido en Checkstyle.

**Impacto**  
Se ajustó `checkstyle/checkstyle.xml`, se repitió la ejecución de Maven y se confirmó que el proyecto ya podía generar fuentes y compilar correctamente.

---

## Decisión 16. Mantener la generación OpenAPI en `target/`
**Decisión**  
Se mantuvo la configuración de generación OpenAPI dentro de la carpeta estándar `target/` de Maven.

**Justificación**  
La generación y compilación ya fueron validadas exitosamente con:
- `mvn clean generate-sources`
- `mvn clean compile`

Dado que el proyecto también será dockerizado, no es indispensable versionar las fuentes generadas en el repositorio.

**Impacto**  
Se priorizó avanzar en la implementación funcional del microservicio, evitando retrabajo innecesario en la configuración 
del plugin mientras el build permanezca reproducible.

---

## Decisión 17. Validar el proyecto incrementalmente con Maven
**Decisión**  
Se adoptó una validación incremental del proyecto usando Maven a medida que avanzó la implementación.

**Justificación**  
Fue necesario comprobar en distintos momentos que:
- el contrato OpenAPI generaba correctamente,
- el proyecto compilaba desde cero,
- y la configuración del build seguía siendo reproducible.

**Impacto**  
Se estableció como práctica:
- usar `mvn clean generate-sources` cuando cambie el contrato o el generador,
- usar `mvn clean compile` cuando cambie la implementación Java,
- reservar `mvn verify` para la validación integral final.

---
## Decisión 18. Corregir `.gitignore` para no excluir código fuente hexagonal
**Decisión**  
Se eliminó la entrada `out/` del archivo `.gitignore`.

**Justificación**  
Durante la revisión con Git se detectó que la regla `out/` estaba ignorando accidentalmente código fuente válido del 
proyecto, específicamente clases ubicadas en:
- `application/port/out`
- `adapter/out`

Estas carpetas forman parte natural de la arquitectura hexagonal y no deben ser excluidas del repositorio.

**Impacto**  
Los archivos de puertos y adaptadores de salida comenzaron a ser correctamente versionados por Git, evitando que partes 
importantes de la implementación quedaran fuera de la entrega final.

---

## Decisión 19. Mantener imports contra paquetes generados y corregir reconocimiento de fuentes generadas
**Decisión**  
Se mantuvo el uso de imports hacia los paquetes generados por OpenAPI y no se movió código generado manualmente a `src/main/java`.

**Justificación**  
Durante la implementación de la capa REST se detectó que las clases generadas por OpenAPI se ubicaban en `target/generated-sources`, por lo que el IDE inicialmente no las resolvía correctamente. Sin embargo, esto no representaba un problema del proyecto ni del build, ya que Maven incorpora esas fuentes generadas al ciclo de compilación.

**Impacto**  
Se optó por:
- conservar la generación estándar en `target/generated-sources`
- recargar el proyecto Maven en IntelliJ
- marcar las fuentes generadas como `Generated Sources Root` cuando fuera necesario

Con esto se evitó acoplar manualmente el proyecto a archivos generados versionados.

---

## Decisión 20. Ajustar el mapper al enum compartido generado por OpenAPI
**Decisión**  
Se corrigió el `PaymentOrderMapper` para usar el tipo `PaymentOrderStatus` generado por OpenAPI en lugar de asumir enums internos tipo `StatusEnum` dentro de cada response model.

**Justificación**  
Durante la integración de la capa REST se detectó que OpenAPI Generator había creado un schema reutilizable compartido para `PaymentOrderStatus`, por lo que los modelos generados (`CreatePaymentOrderResponse`, `PaymentOrder`, `PaymentOrderStatusResponse`) referenciaban ese tipo común y no enums internos propios.

**Impacto**  
Se ajustó el mapper para convertir el estado del dominio hacia:
- `com.hiberus.paymentinitiation.generated.model.PaymentOrderStatus`

Con esto se alineó la implementación con la estructura real del código generado y se evitó acoplar el proyecto a supuestos incorrectos sobre los modelos generados.

---

## Decisión 21. Adaptar timestamps del dominio al tipo temporal generado por OpenAPI
**Decisión**  
Ajusté el mapper REST para convertir los timestamps del dominio desde `Instant` hacia `OffsetDateTime`.

**Justificación**  
Durante la integración con los modelos generados por OpenAPI detecté que los campos definidos como `format: date-time` eran generados como `OffsetDateTime`, mientras que en el dominio estaba usando `Instant` para `createdAt` y `lastUpdatedAt`. Para mantener desacoplado el dominio del contrato HTTP, decidí conservar `Instant` internamente y resolver la conversión en el mapper.

**Impacto**  
Se incorporó una conversión explícita `Instant -> OffsetDateTime` en la capa REST, manteniendo:
- el dominio independiente del formato del contrato OpenAPI
- el contrato HTTP alineado con el código generado
- una representación consistente de fechas en UTC

---

## Decisión 22. Exponer explícitamente las rutas REST en el controller
**Decisión**  
Decidí declarar explícitamente las rutas REST en el `PaymentOrderController` mediante `@RequestMapping`, `@PostMapping` y `@GetMapping`, aun implementando la interfaz generada por OpenAPI.

**Justificación**  
Durante la validación manual detecté que, aunque el contrato OpenAPI estaba correctamente generado y el controller implementaba la interfaz correspondiente, las rutas no estaban siendo expuestas correctamente en runtime y el servicio respondía `404 Not Found`. Para asegurar un comportamiento claro y verificable, opté por hacer explícitos los mappings HTTP en el controller.

**Impacto**  
Se mantuvo el enfoque contract-first porque:
- el contrato OpenAPI siguió siendo la fuente de verdad
- el controller continuó implementando la interfaz generada
- las rutas declaradas manualmente respetaron exactamente los paths definidos en el contrato

Esto permitió que la aplicación registrara correctamente los endpoints y que las pruebas funcionales avanzaran sin ambigüedad.

---

## Decisión 23. Validar el flujo funcional completo de PaymentOrder
**Decisión**  
Validé manualmente el flujo completo del recurso `PaymentOrder` usando Postman.

**Justificación**  
Después de integrar contrato OpenAPI, controller, mapper, casos de uso y persistencia en memoria, era necesario comprobar que los tres endpoints principales funcionaran de extremo a extremo.

**Impacto**  
Se confirmó correctamente el comportamiento de:
- `POST /payment-initiation/payment-orders` con respuesta `201 Created`
- `GET /payment-initiation/payment-orders/{paymentOrderId}` con respuesta `200 OK`
- `GET /payment-initiation/payment-orders/{paymentOrderId}/status` con respuesta `200 OK`

Esto validó que la implementación ya soporta el flujo funcional mínimo exigido por la prueba.

---

## Decisión 24. Priorizar pruebas unitarias del dominio y casos de uso
**Decisión**  
Comencé la fase de pruebas por el dominio y los casos de uso antes de entrar a pruebas de integración.

**Justificación**  
Estas capas concentran la lógica principal del microservicio y permiten validar rápidamente reglas de negocio, excepciones y comportamiento base sin depender aún del entorno HTTP.

**Impacto**  
Se cubrieron primero:
- value objects
- entidad principal `PaymentOrder`
- casos de uso de creación, recuperación completa y recuperación de estado

Esto sienta una base sólida para luego avanzar a pruebas de integración con WebFlux.

---

## Decisión 25. Validar primero el bloque base de pruebas unitarias
**Decisión**  
Ejecuté primero un conjunto base de pruebas unitarias sobre dominio y casos de uso antes de pasar a pruebas de integración.

**Justificación**  
Necesitaba confirmar que la lógica principal del microservicio estuviera estable antes de seguir ampliando cobertura hacia la capa HTTP. Esto también permitía verificar rápidamente que el build Maven seguía sano tras incorporar tests.

**Impacto**  
Se validó exitosamente:
- dominio (`Account`, `InstructedAmount`, `PaymentOrder`)
- casos de uso (`InitiatePaymentOrderService`, `RetrievePaymentOrderService`, `RetrievePaymentOrderStatusService`)
- contexto de arranque de Spring Boot

El resultado fue un `mvn test` exitoso con 19 pruebas ejecutadas y sin fallos.

---

## Decisión 26. Incorporar pruebas de integración HTTP con WebTestClient
**Decisión**  
Añadí pruebas de integración REST con `WebTestClient` para validar el comportamiento del microservicio a través de sus endpoints reales.

**Justificación**  
Después de validar dominio y casos de uso con pruebas unitarias, era necesario comprobar la integración entre:
- controller
- mapper
- casos de uso
- persistencia en memoria
- manejo de errores HTTP

**Impacto**  
Se cubrieron los escenarios principales del flujo `PaymentOrder` mediante llamadas HTTP reales contra el contexto Spring Boot de pruebas.

---

## Decisión 27. Extraer el identificador creado desde el modelo HTTP en pruebas de integración
**Decisión**  
Ajusté las pruebas de integración para obtener `paymentOrderId` deserializando la respuesta HTTP hacia `CreatePaymentOrderResponse`, en lugar de intentar capturarlo directamente desde `jsonPath(...).value(...)`.

**Justificación**  
Durante la implementación de las pruebas con `WebTestClient` detecté que la API disponible de `jsonPath(...).value(...)` en la versión usada no devolvía directamente el valor como `String`. opté por reutilizar el modelo OpenAPI de respuesta.

**Impacto**  
Las pruebas de integración quedaron más estables y tipadas, usando:
- `expectBody(CreatePaymentOrderResponse.class)`
- `returnResult().getResponseBody()`

---

## Decisión 28. Validar la capa REST con pruebas de integración reales
**Decisión**  
Ejecuté pruebas de integración REST con `WebTestClient` para validar el flujo funcional del microservicio a través de sus endpoints reales.

**Justificación**  
Después de completar las pruebas unitarias del dominio y los casos de uso, era necesario comprobar que la capa HTTP también funcionara correctamente integrada con:
- controller
- mapper
- casos de uso
- persistencia en memoria
- manejo de errores

**Impacto**  
Se validó exitosamente mediante `mvn test`:
- `POST /payment-initiation/payment-orders`
- `GET /payment-initiation/payment-orders/{paymentOrderId}`
- `GET /payment-initiation/payment-orders/{paymentOrderId}/status`
- respuesta `422` para fechas pasadas

El resultado fue un build exitoso con 23 pruebas ejecutadas y sin fallos.

---

## Decisión 29. Ajustar la cobertura JaCoCo para excluir código generado
**Decisión**  
Ajusté la configuración de JaCoCo para excluir del cálculo de cobertura el código generado por OpenAPI y ciertas clases de arranque/configuración.

**Justificación**  
Al ejecutar `mvn verify`, el build falló únicamente por cobertura, con una razón de instrucciones cubiertas de 0.41 frente al mínimo requerido de 0.80. El análisis incluía 26 clases, entre ellas código generado y clases de bootstrap que no representan lógica de negocio relevante para la prueba.

**Impacto**  
Se decidió enfocar la métrica de cobertura sobre el código implementado manualmente, excluyendo:
- `com.hiberus.paymentinitiation.generated/**`
- clase principal de Spring Boot
- clases de configuración

Con ello la cobertura refleja de forma más justa la calidad del código desarrollado en la prueba.

---

## Decisión 30. Excluir código generado de SpotBugs
**Decisión**  
Excluí del análisis de SpotBugs el paquete `com.hiberus.paymentinitiation.generated`.

**Justificación**  
Al ejecutar `mvn verify`, SpotBugs falló con 24 hallazgos, todos ubicados en clases generadas por OpenAPI (`generated.model.*`). Dado que este código no fue implementado manualmente y no debe modificarse a mano, decidí excluirlo del análisis estático.

**Impacto**  
El análisis de SpotBugs quedó enfocado en el código desarrollado manualmente, evitando falsos positivos sobre clases generadas y alineando la validación de calidad con el alcance real de la prueba técnica.

---

## Decisión 31. Ajustar correctamente la configuración de SpotBugs a nivel de plugin
**Decisión**  
Reorganicé la configuración de `spotbugs-maven-plugin` dejando el bloque `<configuration>` a nivel del plugin, fuera de `<executions>`, y cambié la ruta del archivo de exclusión con `${project.basedir}/spotbugs/spotbugs-exclude.xml`.

**Justificación**  
Durante la validación de `mvn verify` detecté que no solo importaba la ruta del archivo de exclusión, sino también la forma en que la configuración era aplicada por el plugin. Al ubicar `<configuration>` directamente en el plugin, la exclusión se aplicó correctamente al goal `check` ejecutado en la fase `verify`.

**Impacto**  
Con este ajuste, SpotBugs dejó de reportar hallazgos sobre clases generadas por OpenAPI y `mvn verify` culminó exitosamente.

---

## Decisión 32. Dockerizar la aplicación con build multi-stage
**Decisión**  
Empaqueté el microservicio usando un `Dockerfile` multi-stage y un `docker-compose.yml` sencillo para ejecución local.

**Justificación**  
La prueba pide que la solución pueda ejecutarse de forma reproducible en contenedor. Un build multi-stage permite:
- compilar con Maven en una imagen de build
- ejecutar con una imagen runtime más ligera
- mantener el contenedor final simple.

**Impacto**  
La aplicación quedó preparada para levantarse con:
- `docker compose up --build`

y exponer el servicio en el puerto `8080`.