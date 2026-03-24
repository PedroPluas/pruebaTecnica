# 05 - Coverage Adjustment

## Qué haría yo ahora

Primero, ajustar JaCoCo para excluir código generado y bootstrap/configuración.

Después, si aún falta cobertura, agregar tests de:

- `PaymentOrderMapper`
- `GlobalExceptionHandler`
- `InMemoryPaymentOrderRepositoryAdapter`

## Cambio recomendado en `pom.xml`

Dentro del bloque de `jacoco-maven-plugin`, en la ejecución `report` y también en `check`, agrega estas exclusiones:

```xml
<configuration>
    <excludes>
        <exclude>com/hiberus/paymentinitiation/generated/**</exclude>
        <exclude>com/hiberus/paymentinitiation/PaymentInitiationServiceApplication.class</exclude>
        <exclude>com/hiberus/paymentinitiation/config/**</exclude>
    </excludes>
</configuration>
```

Quedaría así en ambas ejecuciones:

### Ejecución `report`

```xml
<execution>
    <id>report</id>
    <phase>verify</phase>
    <goals>
        <goal>report</goal>
    </goals>
    <configuration>
        <excludes>
            <exclude>com/hiberus/paymentinitiation/generated/**</exclude>
            <exclude>com/hiberus/paymentinitiation/PaymentInitiationServiceApplication.class</exclude>
            <exclude>com/hiberus/paymentinitiation/config/**</exclude>
        </excludes>
    </configuration>
</execution>
```

### Ejecución `check`

```xml
<execution>
    <id>check</id>
    <phase>verify</phase>
    <goals>
        <goal>check</goal>
    </goals>
    <configuration>
        <excludes>
            <exclude>com/hiberus/paymentinitiation/generated/**</exclude>
            <exclude>com/hiberus/paymentinitiation/PaymentInitiationServiceApplication.class</exclude>
            <exclude>com/hiberus/paymentinitiation/config/**</exclude>
        </excludes>
        <rules>
            <rule>
                <element>BUNDLE</element>
                <limits>
                    <limit>
                        <counter>INSTRUCTION</counter>
                        <value>COVEREDRATIO</value>
                        <minimum>0.80</minimum>
                    </limit>
                </limits>
            </rule>
        </rules>
    </configuration>
</execution>
```

## Por qué esto sí tiene sentido

Porque esa cobertura debe reflejar principalmente tu código implementado, no:

- DTOs generados por OpenAPI
- interfaces generadas
- wiring trivial
- bootstrap

Y la prueba técnica está enfocada en arquitectura, contrato, lógica y calidad, no en cubrir clases autogeneradas.

## Luego haz esto

1. Ajusta el `pom.xml`.
2. Ejecuta otra vez:

```bash
mvn verify
```
