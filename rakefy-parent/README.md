# rakefy-parent

POM padre común de los proyectos de Rakefy Studio. Hereda de `spring-boot-starter-parent` y añade:

- Java 25 y comprobación del entorno con `maven-enforcer-plugin` (Java 25 o superior, Maven 3.9 o superior).
- `-parameters` en el compilador (heredado de Spring Boot), necesario para `DependencyNamingRules`.
- Lombok como dependencia opcional y como procesador de anotaciones.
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

### Procesadores de anotaciones adicionales

Si un proyecto añade procesadores (por ejemplo MapStruct), los agrega a la lista del padre para que Lombok siga siendo el
primero:

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <configuration>
        <annotationProcessorPaths combine.children="append">
            <path>
                <groupId>org.projectlombok</groupId>
                <artifactId>lombok-mapstruct-binding</artifactId>
                <version>${lombok-mapstruct-binding.version}</version>
            </path>
            <path>
                <groupId>org.mapstruct</groupId>
                <artifactId>mapstruct-processor</artifactId>
                <version>${mapstruct.version}</version>
            </path>
        </annotationProcessorPaths>
    </configuration>
</plugin>
```

## Publicación

Se publica junto con `rakefy-architecture-rules` desde la raíz de `rakefy-platform` (ver su README).
