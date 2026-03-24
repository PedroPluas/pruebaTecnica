# 06 - Exclusion Generated

Bien. Ahora el problema ya no es tu código funcional, sino SpotBugs analizando clases generadas por OpenAPI.

El log lo deja clarísimo: `mvn verify` ya pasó tests, JaCoCo y empaquetado, pero falla porque SpotBugs reporta 24 bugs, todos dentro de `com.hiberus.paymentinitiation.generated.model.*`, especialmente `CreatePaymentOrderRequest` y `PaymentOrder`, con reglas `EI_EXPOSE_REP` y `EI_EXPOSE_REP2`.

## Qué significa

Eso no es un defecto real de tu implementación.

Es un patrón muy común en DTOs generados: tienen getters/setters de objetos mutables y SpotBugs los marca como “exposición de representación interna”.

Como esas clases:

- fueron generadas por OpenAPI,
- no son el corazón de tu lógica,
- y además no deberías editar manualmente,

lo correcto es excluir el paquete generado del análisis de SpotBugs.

## Solución recomendada

### 1. Crea este archivo

`spotbugs/spotbugs-exclude.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<FindBugsFilter>
    <Match>
        <Package name="com.hiberus.paymentinitiation.generated"/>
    </Match>
</FindBugsFilter>
```

### 2. Ajusta el plugin de SpotBugs en tu `pom.xml`

Reemplaza tu bloque actual de SpotBugs por este:

```xml
<plugin>
    <groupId>com.github.spotbugs</groupId>
    <artifactId>spotbugs-maven-plugin</artifactId>
    <version>${spotbugs.plugin.version}</version>
    <executions>
        <execution>
            <id>spotbugs-check</id>
            <phase>verify</phase>
            <goals>
                <goal>check</goal>
            </goals>
            <configuration>
                <effort>Max</effort>
                <threshold>Low</threshold>
                <failOnError>true</failOnError>
                <excludeFilterFile>spotbugs/spotbugs-exclude.xml</excludeFilterFile>
            </configuration>
        </execution>
    </executions>
</plugin>
```
