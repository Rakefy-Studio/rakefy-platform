package com.rakefystudio.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.constructors;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Cada tipo de clase en su paquete (docs/AGENTS.md §3 y §6). Las anotaciones se referencian por nombre para que la
 * librería no dependa de Spring ni de JPA.
 *
 * <p>Se usa con {@code @ArchTest static final ArchTests placement = ArchTests.in(ComponentPlacementRules.class);}.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ComponentPlacementRules {

    private static final String ROOT = ArchitectureRoot.get();

    private static final String CONTROLLER = ROOT + "..infrastructure.in.rest.controller..";
    private static final String HANDLER = ROOT + "..infrastructure.in.rest.handler..";
    private static final String ENTITY = ROOT + "..infrastructure.out.persistence.entity..";
    private static final String REPOSITORY = ROOT + "..infrastructure.out.persistence.repository..";
    private static final String CONFIG = ROOT + ".infrastructure.config..";

    @ArchTest
    public static final ArchRule jpa_entities_live_in_entity_package = classes()
            .that().areAnnotatedWith("jakarta.persistence.Entity")
            .should().resideInAPackage(ENTITY)
            .allowEmptyShould(true);

    @ArchTest
    public static final ArchRule spring_data_repositories_live_in_repository_package = classes()
            .that().areAssignableTo("org.springframework.data.repository.Repository")
            .should().resideInAPackage(REPOSITORY)
            .allowEmptyShould(true);

    @ArchTest
    public static final ArchRule adapters_are_components = noClasses()
            .should().beAnnotatedWith("org.springframework.stereotype.Repository")
            .allowEmptyShould(true)
            .because("los adaptadores de salida son @Component: los repositorios Spring Data ya traducen las excepciones");

    @ArchTest
    public static final ArchRule rest_controllers_live_in_controller_package = classes()
            .that().areAnnotatedWith("org.springframework.web.bind.annotation.RestController")
            .should().resideInAPackage(CONTROLLER)
            .allowEmptyShould(true);

    @ArchTest
    public static final ArchRule exception_handlers_live_in_handler_package = classes()
            .that().areAnnotatedWith("org.springframework.web.bind.annotation.RestControllerAdvice")
            .should().resideInAPackage(HANDLER)
            .allowEmptyShould(true);

    @ArchTest
    public static final ArchRule spring_configurations_live_in_config_package = classes()
            .that().areAnnotatedWith("org.springframework.context.annotation.Configuration")
            .should().resideInAPackage(CONFIG)
            .allowEmptyShould(true);

    @ArchTest
    public static final ArchRule mapper_helpers_live_in_module_or_shared_helper_package = noClasses()
            .should().resideInAnyPackage(ROOT + "..infrastructure.in..helper..", ROOT + "..infrastructure.out..helper..")
            .allowEmptyShould(true)
            .because("los helpers de mappers de un módulo van juntos en <módulo>.infrastructure.mapper.helper "
                    + "y los comunes a todos los módulos en shared.helper");

    @ArchTest
    public static final ArchRule helper_classes_have_no_public_constructor = constructors()
            .that().areDeclaredInClassesThat().resideInAPackage(ROOT + "..helper..")
            .and().areDeclaredInClassesThat().areNotRecords()
            .should().notBePublic()
            .allowEmptyShould(true)
            .because("los helpers son clases de utilidad: llevan @NoArgsConstructor(access = AccessLevel.PRIVATE) "
                    + "(docs/AGENTS.md §2)");
}
