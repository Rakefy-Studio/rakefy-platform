# rakefy-parent

POM padre común de los proyectos de Rakefy Studio. Hereda de `spring-boot-starter-parent` y añade:

- Java 25 y comprobación del entorno con `maven-enforcer-plugin` (Java 25 o superior, Maven 3.9 o superior).
- `-parameters` en el compilador (heredado de Spring Boot), necesario para `DependencyNamingRules`.
- Lombok como dependencia opcional y como procesador de anotaciones.
- Versión gestionada de MapStruct y su procesador de anotaciones, configurado para funcionar con Lombok.
- `archunit-junit5` y `rakefy-architecture-rules` en scope `test` para todos los hijos.

## Uso

```xml
<parent>
    <groupId>com.rakefystudio</groupId>
    <artifactId>rakefy-parent</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <relativePath/>
</parent>
```

Después, configura las reglas en el proyecto como explica el README de `rakefy-architecture-rules`.

### MapStruct

El padre gestiona la versión de MapStruct y configura su procesador junto con el de Lombok. Un proyecto con mappers solo
declara la dependencia, sin versión:

```xml
<dependency>
    <groupId>org.mapstruct</groupId>
    <artifactId>mapstruct</artifactId>
</dependency>
```

### Procesadores de anotaciones adicionales

Si un proyecto añade otros procesadores, los agrega a la lista del padre para que Lombok y MapStruct sigan siendo los
primeros:

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <configuration>
        <annotationProcessorPaths combine.children="append">
            <path>
                <groupId>GRUPO</groupId>
                <artifactId>PROCESADOR</artifactId>
                <version>VERSION</version>
            </path>
        </annotationProcessorPaths>
    </configuration>
</plugin>
```

## Publicación

Se publica junto con `rakefy-architecture-rules` desde la raíz de `rakefy-platform` (ver su README).
