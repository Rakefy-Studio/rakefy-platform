# rakefy-architecture-rules

Reglas ArchUnit compartidas de la arquitectura hexagonal por módulo de Rakefy Studio. Son la verificación automática de
las normas del `AGENTS.md` de la raíz de cada proyecto (§1, §2, §3, §4 y §6), cuyo original es
[`rakefy-platform/AGENTS.md`](../AGENTS.md).

La librería referencia Spring, JPA y MapStruct solo por nombre: no añade esas dependencias a los proyectos que la usan.

## Conjuntos de reglas

| Clase | Qué comprueba | ¿Necesita la raíz? |
|---|---|---|
| `HexagonalRules` | Capas hacia dentro, dominio y `shared` en Java puro, aplicación sin HTTP ni JPA, adaptadores de entrada y salida aislados, puertos como interfaces y con sufijo `*Port` | Sí |
| `ComponentPlacementRules` | `@Entity`, repositorios, `@RestController`, `@RestControllerAdvice` y `@Configuration` en su paquete; sin `@Repository`; helpers en su sitio y sin constructor público | Sí |
| `JpaPersistenceRules` | Solo Spring Data JPA con JPQL: sin JDBC, sin consultas nativas, sin `EntityManager` ni `Session` | No |
| `DependencyNamingRules` | Dependencias inyectadas con el nombre de su tipo en camelCase; si un constructor o método `@Bean` recibe varias del mismo tipo, `<calificador><Tipo>` y `@Qualifier` cuando inyecta Spring (requiere `-parameters`) | No |
| `ModuleRules` | Mapa de módulos propio de cada proyecto: dependencias permitidas, contrato entre módulos, ciclos y funcionalidades | Se pasa al construirlo |

Todas las reglas permiten paquetes todavía vacíos (`allowEmptyShould(true)`), así que no hace falta
`archRule.failOnEmptyShould=false`.

## Uso en un proyecto

Con `rakefy-parent` como padre, la librería y `archunit-junit5` ya están disponibles en las pruebas.

`src/test/resources/archunit.properties`:

```properties
rakefy.architecture.root=com.rakefystudio.studio
```

`src/test/java/.../architecture/HexagonalArchitectureTest.java`:

```java
@AnalyzeClasses(packages = HexagonalArchitectureTest.ROOT,
        importOptions = { ImportOption.DoNotIncludeTests.class, ImportOption.DoNotIncludeJars.class })
class HexagonalArchitectureTest {

    static final String ROOT = "com.rakefystudio.studio";

    private static final ModuleRules MODULES = ModuleRules.forRoot(ROOT)
            .universalModule("access")
            .module("catalog")
            .module("billing", "catalog")
            .build();

    @ArchTest static final ArchTests hexagonal = ArchTests.in(HexagonalRules.class);
    @ArchTest static final ArchTests placement = ArchTests.in(ComponentPlacementRules.class);

    @ArchTest static final ArchRule modules_depend_only_on_allowed_modules = MODULES.modulesDependOnlyOnAllowedModules();
    @ArchTest static final ArchRule modules_access_each_other_only_through_use_cases_and_domain =
            MODULES.modulesAccessEachOtherOnlyThroughUseCasesAndDomain();
    @ArchTest static final ArchRule modules_are_free_of_cycles = MODULES.modulesAreFreeOfCycles();

    // Reglas exclusivas del proyecto, si las hay
}
```

Las reglas de persistencia y de nombres vigilan también el código de pruebas, así que van en otra clase importada con
`DoNotIncludeJars`:

```java
@AnalyzeClasses(packages = HexagonalArchitectureTest.ROOT, importOptions = ImportOption.DoNotIncludeJars.class)
class CodeConventionsArchitectureTest {

    @ArchTest static final ArchTests persistence = ArchTests.in(JpaPersistenceRules.class);
    @ArchTest static final ArchTests naming = ArchTests.in(DependencyNamingRules.class);
}
```

`DoNotIncludeJars` es importante porque la propia librería vive en `com.rakefystudio.architecture`: sin esa opción
entraría en el análisis de un proyecto cuya raíz sea `com.rakefystudio`.

## Desarrollo

- Cada regla tiene una prueba de control (`*ControlTest`) que comprueba que detecta las infracciones deliberadas de
  `src/test/java/com/rakefystudio/architecture/fixture`. Una regla nueva o modificada llega con su fixture y su prueba.
- Versionado semántico: endurecer una regla (puede romper el build de un proyecto) es un cambio *major*; añadir una
  regla opcional o relajar una es *minor*; corregir un falso positivo es *patch*.
- Se publica junto con `rakefy-parent` desde la raíz de `rakefy-platform` (ver su README).
