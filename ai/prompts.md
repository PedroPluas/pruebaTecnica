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

## Prompt 03 - Borrador del contrato OpenAPI
**Objetivo**  
Generar una primera versión de `openapi.yaml` alineada al enunciado, a Postman y a los samples SOAP.

**Prompt**  
"Genera un openapi.yaml para un microservicio BIAN Payment Initiation / PaymentOrder con los endpoints POST create, GET by id y GET status, usando los campos identificados en el WSDL y los payloads de Postman."

**Resumen de la respuesta**  
La IA generó un contrato OpenAPI 3.0.3 con:
- los tres endpoints requeridos
- schemas reutilizables
- parámetros de path
- ejemplos de request y response
- errores modelados con `application/problem+json`

**Artefacto o decisión derivada**  
Se creó la versión inicial de:
- `src/main/resources/openapi/payment-initiation-api.yaml`

**Validación/corrección humana**  
Se revisó manualmente:
- que los endpoints coincidieran con el PDF y Postman
- que el request de creación respetara `externalReference`, `debtorAccount`, `creditorAccount` e `instructedAmount`
- que el enum de estados solo incluyera valores realmente observados en los samples

---

## Prompt 04 - Configuración Maven y estructura hexagonal
**Objetivo**  
Definir el `pom.xml` y la estructura de carpetas del proyecto para iniciar la implementación sin retrabajo.

**Prompt**  
"Genera un pom.xml para Spring Boot 3 con WebFlux, validation, openapi-generator, JaCoCo, Checkstyle, SpotBugs, JUnit 5, Mockito y AssertJ. Además propón una estructura hexagonal concreta para este microservicio."

**Resumen de la respuesta**  
La IA propuso un `pom.xml` con plugins de generación OpenAPI y calidad, y una estructura basada en:
- dominio
- aplicación
- puertos
- adaptadores
- configuración
- código generado

**Artefacto o decisión derivada**  
Se definieron:
- `pom.xml`
- estructura base del proyecto
- nombres iniciales de clases y paquetes

**Validación/corrección humana**  
Se revisó manualmente que la estructura mantuviera separación hexagonal real y se adaptó el pom.xml inicial generado 
por `spring initializr` com el `pom.xml` porporcioando con el prompt para que estuviera alineado con los requisitos del PDF.

---

## Prompt 05 - Archivos base del proyecto
**Objetivo**  
Generar los archivos base necesarios para arrancar el microservicio con una configuración mínima y consistente.

**Prompt**  
"Genera los archivos base del arranque del proyecto: `PaymentInitiationApplication.java`, `application.properties`, `checkstyle/checkstyle.xml` y `.gitignore`."

**Resumen de la respuesta**  
La IA propuso:
- clase principal Spring Boot
- configuración básica de aplicación y Actuator
- archivo inicial de reglas Checkstyle
- `.gitignore` adaptado a un proyecto Maven con IntelliJ

**Artefacto o decisión derivada**  
Se definieron:
- `src/main/java/com/hiberus/paymentinitiation/PaymentInitiationApplication.java`
- `src/main/resources/application.properties`
- `checkstyle/checkstyle.xml`
- `.gitignore`

**Validación/corrección humana**  
Se revisó manualmente:
- que el puerto fuera 8080
- que Actuator expusiera endpoints útiles para validación local
- que el `.gitignore` no excluyera accidentalmente archivos necesarios para la prueba
- si el código generado por OpenAPI debía versionarse o no.

---

## Prompt 06 - Modelo de dominio inicial
**Objetivo**  
Definir el modelo de dominio base para la entidad `PaymentOrder` y sus value objects.

**Prompt**  
"Genera los archivos del dominio para este microservicio: `Account.java`, `InstructedAmount.java`, `PaymentOrderStatus.java` y `PaymentOrder.java`, manteniendo un modelo pequeño, validado y alineado con el contrato REST."

**Resumen de la respuesta**  
La IA propuso:
- `Account` como value object con `iban`
- `InstructedAmount` como value object con `amount` y `currency`
- `PaymentOrderStatus` como enum
- `PaymentOrder` como agregado principal con campos de negocio y timestamps

También sugirió un método de fábrica para crear órdenes con estado inicial `ACCEPTED`.

**Artefacto o decisión derivada**  
Se definieron:
- `domain/model/Account.java`
- `domain/model/InstructedAmount.java`
- `domain/model/PaymentOrderStatus.java`
- `domain/model/PaymentOrder.java`

**Validación/corrección humana**  
Se revisó manualmente:
- que el dominio mantuviera solo los estados confirmados por los samples
- que no se aplicara una validación IBAN demasiado estricta para no romper compatibilidad con los ejemplos entregados
- que la entidad principal no dependiera de Spring ni de infraestructura

---

## Prompt 07 - Decisión sobre versionado de código generado
**Objetivo**  
Evaluar si era necesario mover el código OpenAPI generado fuera de `target/` para versionarlo en el repositorio.

**Prompt**  
"¿Realmente afecta que el código generado por OpenAPI quede en `target/`, considerando que el proyecto igual será dockerizado?"

**Resumen de la respuesta**  
La IA indicó que no es un problema crítico mientras:
- el build Maven regenere correctamente las fuentes
- el proyecto compile sin errores
- el README documente cómo construirlo
- la dockerización reproduzca el build

También sugirió priorizar la implementación funcional antes que refinar la ubicación del código generado.

**Artefacto o decisión derivada**  
Se decidió mantener temporalmente la generación OpenAPI en `target/`.

**Validación/corrección humana**  
Se confirmó que el proyecto ya genera y compila correctamente, por lo que no era necesario ajustar el plugin en esta etapa.

---

## Prompt 08 - Puertos de aplicación
**Objetivo**  
Definir los puertos de entrada y salida de la capa de aplicación para soportar los tres casos de uso principales del servicio.

**Prompt**  
"Genera los puertos de aplicación para este microservicio hexagonal: `InitiatePaymentOrderUseCase`, `RetrievePaymentOrderUseCase`, `RetrievePaymentOrderStatusUseCase` y `PaymentOrderRepositoryPort`."

**Resumen de la respuesta**  
La IA propuso:
- un puerto de entrada para iniciar órdenes usando un command object
- un puerto de entrada para recuperar la orden completa
- un puerto de entrada para recuperar solo el estado
- un puerto de salida para persistencia y búsqueda por identificador

**Artefacto o decisión derivada**  
Se definieron:
- `application/port/in/InitiatePaymentOrderUseCase.java`
- `application/port/in/RetrievePaymentOrderUseCase.java`
- `application/port/in/RetrievePaymentOrderStatusUseCase.java`
- `application/port/out/PaymentOrderRepositoryPort.java`

**Validación/corrección humana**  
Se revisó manualmente que los puertos reflejaran exactamente las capacidades pedidas por la prueba y que no introdujeran 
dependencias de infraestructura.

---

## Prompt 09 - Excepciones y servicios de caso de uso
**Objetivo**  
Implementar las excepciones de dominio y los servicios de caso de uso para iniciar una orden, recuperarla y consultar su estado.

**Prompt**  
"Genera las clases `PaymentOrderNotFoundException`, `BusinessValidationException`, `InitiatePaymentOrderService`, `RetrievePaymentOrderService` y `RetrievePaymentOrderStatusService` para este microservicio hexagonal."

**Resumen de la respuesta**  
La IA propuso:
- una excepción para orden no encontrada
- una excepción para validaciones de negocio
- un caso de uso para creación con validación de fecha y generación de `paymentOrderId`
- un caso de uso para recuperar la orden completa
- un caso de uso para recuperar solo el estado

**Artefacto o decisión derivada**  
Se definieron:
- `domain/exception/PaymentOrderNotFoundException.java`
- `domain/exception/BusinessValidationException.java`
- `application/usecase/InitiatePaymentOrderService.java`
- `application/usecase/RetrievePaymentOrderService.java`
- `application/usecase/RetrievePaymentOrderStatusService.java`

**Validación/corrección humana**  
Se revisó manualmente que los servicios dependieran solo de puertos, que la regla de fecha pasada se alineara al contrato y que el uso de `Clock` favoreciera la testabilidad.

---

## Prompt 10 - Corrección de configuración Checkstyle
**Objetivo**  
Resolver un fallo de build al ejecutar `mvn clean generate-sources`.

**Prompt**  
"Al ejecutar Maven falla Checkstyle con el error: `TreeWalker is not allowed as a parent of LineLength`. Explica la causa y corrige el archivo `checkstyle.xml`."

**Resumen de la respuesta**  
La IA identificó que el módulo `LineLength` estaba mal ubicado dentro de `TreeWalker`, cuando debía declararse directamente bajo `Checker`.

**Artefacto o decisión derivada**  
Se corrigió:
- `checkstyle/checkstyle.xml`

**Validación/corrección humana**  
Se verificó manualmente el log de Maven, se reemplazó la configuración de Checkstyle y se volvió a ejecutar el build.

---

## Prompt 11 - Validación de generación OpenAPI
**Objetivo**  
Verificar que el proyecto pudiera generar código desde el contrato OpenAPI dentro del ciclo normal de Maven.

**Prompt**  
"Indícame cuándo debo ejecutar el proyecto dentro de un enfoque contract-first y qué comando usar para validar la generación del código a partir del `openapi.yaml`."

**Resumen de la respuesta**  
La IA indicó que primero debía validarse la generación de fuentes y la compilación, usando:
- `mvn clean generate-sources`
- `mvn clean compile`

También aclaró que contract-first implica definir primero el contrato OpenAPI y después generar interfaces/modelos antes de implementar controladores.

**Artefacto o decisión derivada**  
Se ejecutó Maven correctamente y se verificó la generación de código OpenAPI.

**Validación/corrección humana**  
Se confirmó que los archivos generados aparecieron dentro de `target/`, lo que validó la configuración inicial del plugin.

---

## Prompt 12 - Repositorio en memoria y configuración de beans
**Objetivo**  
Implementar una persistencia simple en memoria y configurar el wiring de Spring para los casos de uso del servicio.

**Prompt**  
"Genera `InMemoryPaymentOrderRepositoryAdapter.java` y `BeanConfiguration.java` para conectar el repositorio en memoria con los casos de uso del microservicio."

**Resumen de la respuesta**  
La IA propuso:
- un adaptador de persistencia en memoria basado en `ConcurrentHashMap`
- una clase de configuración Spring con beans para:
    - repositorio
    - `Clock`
    - caso de uso de creación
    - caso de uso de consulta completa
    - caso de uso de consulta de estado

**Artefacto o decisión derivada**  
Se definieron:
- `adapter/out/persistence/inmemory/InMemoryPaymentOrderRepositoryAdapter.java`
- `config/BeanConfiguration.java`

**Validación/corrección humana**  
Se revisó manualmente que el repositorio implementara el puerto de salida correcto y que la configuración conectara los casos de uso sin acoplar el dominio a Spring.

---

## Prompt 13 - Adaptador REST y cumplimiento del contrato HTTP
**Objetivo**  
Implementar la capa de entrada REST para conectar el contrato OpenAPI generado con los casos de uso del microservicio.

**Prompt**  
"Genera `PaymentOrderMapper.java`, `PaymentOrderController.java` y `GlobalExceptionHandler.java` para este microservicio, conectando las interfaces generadas por OpenAPI con la lógica hexagonal y usando WebFlux en la capa HTTP."

**Resumen de la respuesta**  
La IA propuso:
- un mapper para convertir request/response generados a dominio y viceversa
- un controller reactivo con `Mono<ResponseEntity<...>>`
- un manejador global de excepciones usando `ProblemDetail`

También se indicó que el nombre exacto de la interfaz generada por OpenAPI podía requerir un ajuste menor según el código generado real.

**Artefacto o decisión derivada**  
Se definieron:
- `adapter/in/rest/PaymentOrderMapper.java`
- `adapter/in/rest/PaymentOrderController.java`
- `adapter/in/rest/GlobalExceptionHandler.java`

**Validación/corrección humana**  
Se verificará manualmente el nombre real de la interfaz generada y la firma exacta de los métodos para ajustar el controller al código generado por OpenAPI.

---

## Prompt 14 - Ajuste del mapper al código realmente generado
**Objetivo**  
Resolver un error de compilación en el mapper al convertir el estado del dominio hacia los modelos generados por OpenAPI.

**Prompt**  
"El mapper falla porque `CreatePaymentOrderResponse.StatusEnum` no existe. El código generado muestra que `status` es de tipo `PaymentOrderStatus`. ¿Cómo debo corregirlo?"

**Resumen de la respuesta**  
La IA explicó que OpenAPI Generator había creado `PaymentOrderStatus` como un schema reutilizable compartido, por lo que los modelos generados no contenían enums internos `StatusEnum`. Se indicó corregir el mapper para usar directamente:
- `com.hiberus.paymentinitiation.generated.model.PaymentOrderStatus.valueOf(...)`

**Artefacto o decisión derivada**  
Se corrigió:
- `adapter/in/rest/PaymentOrderMapper.java`

**Validación/corrección humana**  
Se revisó manualmente el código generado de `CreatePaymentOrderResponse` y se confirmó que el campo `status` utilizaba el tipo compartido `PaymentOrderStatus`.

---

## Prompt 15 - Conversión de `Instant` a `OffsetDateTime`
**Objetivo**  
Resolver un error de tipos temporales al mapear el dominio hacia los modelos generados por OpenAPI.

**Prompt**  
"El mapper falla porque `createdAt` y `lastUpdatedAt` en el dominio son `Instant`, pero los modelos generados esperan `OffsetDateTime`. ¿Cómo debo resolverlo correctamente?"

**Resumen de la respuesta**  
La IA explicó que OpenAPI Generator transforma campos `format: date-time` a `OffsetDateTime`, por lo que era necesario convertir explícitamente los valores del dominio. Se propuso resolverlo en el mapper usando `OffsetDateTime.ofInstant(..., ZoneOffset.UTC)`.

**Artefacto o decisión derivada**  
Se corrigió:
- `adapter/in/rest/PaymentOrderMapper.java`

**Validación/corrección humana**  
Se revisó el tipo real de los campos generados por OpenAPI y se ajustó el mapper para mantener `Instant` en el dominio y realizar la conversión únicamente en la capa REST.

---
## Prompt 16 - Generación de tests unitarios de dominio y casos de uso
**Objetivo**  
Cubrir con pruebas unitarias el dominio y los casos de uso principales del microservicio.

**Prompt**  
"Genera tests unitarios para `Account`, `InstructedAmount`, `PaymentOrder`, `InitiatePaymentOrderService`, `RetrievePaymentOrderService` y `RetrievePaymentOrderStatusService` usando JUnit 5, Mockito y AssertJ."

**Resumen de la respuesta**  
La IA propuso tests unitarios para:
- validaciones de `Account`
- validaciones de `InstructedAmount`
- creación y transición de estado en `PaymentOrder`
- creación válida e inválida en `InitiatePaymentOrderService`
- recuperación por id
- recuperación de estado
- excepciones por recurso inexistente

**Artefacto o decisión derivada**  
Se crearon pruebas unitarias para el dominio y la capa de casos de uso.

**Validación/corrección humana**  
Se revisará que los tests reflejen exactamente las reglas implementadas en el proyecto y que sus expected values coincidan con la lógica real.

---

## Prompt 17 - Validación del bloque inicial de pruebas
**Objetivo**  
Interpretar el resultado de `mvn test` después de incorporar los primeros tests unitarios del proyecto.

**Prompt**  
"Ejecuté `mvn test` y este fue el resultado. Ayúdame a interpretar si ya quedó bien validada esta fase inicial de pruebas."

**Resumen de la respuesta**  
La IA indicó que el resultado era positivo porque:
- las pruebas unitarias del dominio y de los casos de uso pasaron correctamente
- el test de contexto de Spring Boot también se ejecutó sin errores
- el proyecto seguía integrando bien generación OpenAPI, compilación y ejecución de tests dentro del ciclo Maven

**Artefacto o decisión derivada**  
Se dio por validada la primera fase de pruebas del proyecto.

**Validación/corrección humana**  
Se revisó manualmente el log de Maven y se confirmó que se ejecutaron 19 pruebas sin fallos ni errores.

---

## Prompt 18 - Pruebas de integración REST con WebTestClient
**Objetivo**  
Cubrir con pruebas de integración los endpoints principales del microservicio usando `WebTestClient`.

**Prompt**  
"Genera una prueba de integración `PaymentOrderControllerIntegrationTest` con `WebTestClient` que cubra creación, consulta por id, consulta de estado y validación de fecha pasada."

**Resumen de la respuesta**  
La IA propuso una prueba de integración con `@SpringBootTest` y `@AutoConfigureWebTestClient` para validar:
- `POST /payment-initiation/payment-orders` con `201`
- `GET /payment-initiation/payment-orders/{id}` con `200`
- `GET /payment-initiation/payment-orders/{id}/status` con `200`
- `POST` con fecha inválida y respuesta `422`

**Artefacto o decisión derivada**  
Se creó:
- `src/test/java/com/hiberus/paymentinitiation/integration/rest/PaymentOrderControllerIntegrationTest.java`

**Validación/corrección humana**  
Se ejecutará `mvn test` para confirmar que la integración HTTP funciona correctamente con el contrato, controller, mapper, casos de uso y persistencia en memoria.

---

## Prompt 19 - Validación final de pruebas unitarias e integración
**Objetivo**  
Interpretar el resultado de `mvn test` después de incorporar las pruebas de integración REST con `WebTestClient`.

**Prompt**  
"Ejecuté `mvn test` después de agregar los tests de integración. Ayúdame a interpretar si ya quedó bien validada esta fase de pruebas."

**Resumen de la respuesta**  
La IA indicó que el resultado era muy positivo porque:
- las pruebas de integración REST pasaron correctamente
- el test de contexto de Spring Boot también pasó
- los unit tests de dominio y casos de uso continuaron estables
- el build Maven siguió integrando correctamente generación OpenAPI, compilación y ejecución de pruebas

**Artefacto o decisión derivada**  
Se dio por validada la fase de pruebas unitarias e integración del microservicio.

**Validación/corrección humana**  
Se revisó manualmente el log de Maven y se confirmó que se ejecutaron 23 pruebas sin fallos ni errores, incluyendo 4 pruebas de integración HTTP reales.

---

## Prompt 20 - Resolver fallo de `mvn verify` por cobertura JaCoCo
**Objetivo**  
Entender por qué `mvn verify` falló si tests, compilación y empaquetado ya estaban pasando correctamente.

**Prompt**  
"Ejecuté `mvn verify` y todo pasa excepto JaCoCo, que reporta 0.41 de cobertura frente a 0.80 mínimo. ¿Cómo lo corrijo de forma razonable?"

**Resumen de la respuesta**  
La IA explicó que el fallo estaba concentrado únicamente en cobertura JaCoCo y sugirió excluir del cálculo el código generado por OpenAPI, la clase principal de Spring Boot y la configuración, para que la métrica reflejara el código implementado manualmente.

**Artefacto o decisión derivada**  
Se ajustó la configuración de:
- `jacoco-maven-plugin` en `pom.xml`

**Validación/corrección humana**  
Se confirmó en el log que el build fallaba solo por cobertura y que JaCoCo estaba analizando 26 clases, incluyendo código no relevante para medir la lógica principal del ejercicio.

---

## Prompt 21 - Resolver fallo de SpotBugs por clases generadas
**Objetivo**  
Corregir el fallo de `mvn verify` provocado por hallazgos de SpotBugs en clases generadas por OpenAPI.

**Prompt**  
"Ejecuté `mvn verify` y SpotBugs falla con múltiples errores `EI_EXPOSE_REP` y `EI_EXPOSE_REP2` sobre clases dentro de `com.hiberus.paymentinitiation.generated.model`. ¿Cómo lo corrijo?"

**Resumen de la respuesta**  
La IA explicó que los hallazgos provenían de DTOs generados por OpenAPI y no de la lógica implementada manualmente. Propuso excluir el paquete `com.hiberus.paymentinitiation.generated` del análisis de SpotBugs mediante un archivo de filtro XML y la configuración del plugin en `pom.xml`.

**Artefacto o decisión derivada**  
Se creó:
- `spotbugs/spotbugs-exclude.xml`

Y se ajustó:
- `spotbugs-maven-plugin` en `pom.xml`

**Validación/corrección humana**  
Se confirmó en el log que los 24 hallazgos de SpotBugs estaban concentrados exclusivamente en clases generadas, por lo que la exclusión era consistente con el objetivo de evaluar solo el código implementado manualmente.