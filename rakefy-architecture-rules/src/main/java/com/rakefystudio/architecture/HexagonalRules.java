package com.rakefystudio.architecture;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Dependencias entre capas y puertos de la arquitectura hexagonal por módulo (docs/AGENTS.md §6): cada módulo repite
 * {@code domain}, {@code application} e {@code infrastructure}, y {@code shared} es el vocabulario común.
 *
 * <p>Se usa con {@code @ArchTest static final ArchTests hexagonal = ArchTests.in(HexagonalRules.class);}.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class HexagonalRules {

    private static final String ROOT = ArchitectureRoot.get();

    private static final String SHARED = ROOT + ".shared..";
    // Cualquier módulo; el dominio excluye shared, que es su propia capa
    private static final String DOMAIN = ROOT + "..domain..";
    private static final String APPLICATION = ROOT + "..application..";
    private static final String INFRASTRUCTURE = ROOT + "..infrastructure..";

    // Sin ".." final: solo el paquete exacto (los subpaquetes, p. ej. port.in.request, quedan libres).
    private static final String PORT_IN = ROOT + "..application.port.in";
    private static final String PORT_OUT = ROOT + "..application.port.out";

    private static final String ADAPTERS_IN = ROOT + "..infrastructure.in..";
    private static final String ADAPTERS_OUT = ROOT + "..infrastructure.out..";

    @ArchTest
    public static final ArchRule layers_only_depend_inwards = layeredArchitecture()
            .consideringOnlyDependenciesInLayers()
            .withOptionalLayers(true)
            .layer("Domain").definedBy(resideInAPackage(DOMAIN).and(resideInAPackage(SHARED).negate()))
            .layer("Application").definedBy(APPLICATION)
            .layer("Infrastructure").definedBy(INFRASTRUCTURE)
            .layer("Shared").definedBy(SHARED)
            .whereLayer("Infrastructure").mayNotBeAccessedByAnyLayer()
            .whereLayer("Application").mayOnlyBeAccessedByLayers("Infrastructure")
            .whereLayer("Domain").mayOnlyBeAccessedByLayers("Application", "Infrastructure")
            .whereLayer("Shared").mayNotAccessAnyLayer();

    @ArchTest
    public static final ArchRule domain_is_pure_java = classes()
            .that().resideInAPackage(DOMAIN).and().resideOutsideOfPackage(SHARED)
            .should().onlyDependOnClassesThat()
            .resideInAnyPackage("java..", "lombok..", DOMAIN, SHARED)
            .allowEmptyShould(true)
            .because("el dominio es Java puro: sin Spring, JPA, Jackson ni otros frameworks");

    @ArchTest
    public static final ArchRule shared_is_pure_java = classes()
            .that().resideInAPackage(SHARED)
            .should().onlyDependOnClassesThat()
            .resideInAnyPackage("java..", "lombok..", SHARED)
            .allowEmptyShould(true)
            .because("shared debe poder usarse desde cualquier capa y módulo, incluido el dominio");

    @ArchTest
    public static final ArchRule application_knows_neither_http_nor_jpa = noClasses()
            .that().resideInAPackage(APPLICATION)
            .should().dependOnClassesThat().resideInAnyPackage(
                    "jakarta.persistence..", "org.hibernate..",
                    "org.springframework.data.jpa..", "org.springframework.data.repository..",
                    "org.springframework.web..", "jakarta.servlet..")
            .allowEmptyShould(true)
            .because("la aplicación habla con el exterior solo a través de sus puertos");

    @ArchTest
    public static final ArchRule inbound_adapters_do_not_use_outbound_adapters = noClasses()
            .that().resideInAPackage(ADAPTERS_IN)
            .should().dependOnClassesThat().resideInAPackage(ADAPTERS_OUT)
            .allowEmptyShould(true)
            .because("los controladores pasan por los casos de uso, nunca acceden directamente a la persistencia");

    @ArchTest
    public static final ArchRule outbound_adapters_do_not_use_inbound_adapters = noClasses()
            .that().resideInAPackage(ADAPTERS_OUT)
            .should().dependOnClassesThat().resideInAPackage(ADAPTERS_IN)
            .allowEmptyShould(true)
            .because("la persistencia no conoce los DTOs ni los controladores REST");

    @ArchTest
    public static final ArchRule ports_are_interfaces = classes()
            .that().resideInAnyPackage(PORT_IN, PORT_OUT)
            .should().beInterfaces()
            .allowEmptyShould(true)
            .because("los puertos son contratos; sus implementaciones van en application.service o en infrastructure.out");

    @ArchTest
    public static final ArchRule outbound_ports_end_with_port = classes()
            .that().resideInAPackage(PORT_OUT)
            .should().haveSimpleNameEndingWith("Port")
            .allowEmptyShould(true)
            .because("los puertos de persistencia son *RepositoryPort y el resto *Port; el sufijo Store no se usa");
}
