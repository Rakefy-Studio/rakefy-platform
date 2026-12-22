package com.rakefystudio.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;

import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Acceso a datos: solo Spring Data JPA con JPQL (docs/AGENTS.md §4). No depende del paquete raíz.
 *
 * <p>Se usa con {@code @ArchTest static final ArchTests persistence = ArchTests.in(JpaPersistenceRules.class);}. Para
 * vigilar también el código de pruebas, impórtalo con {@code ImportOption.DoNotIncludeJars} en lugar de
 * {@code ImportOption.DoNotIncludeTests}.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class JpaPersistenceRules {

    private static final String QUERY = "org.springframework.data.jpa.repository.Query";

    @ArchTest
    public static final ArchRule no_jdbc_access = noClasses()
            .should().dependOnClassesThat().resideInAnyPackage("org.springframework.jdbc..", "java.sql..")
            .allowEmptyShould(true)
            .because("el acceso a datos es solo JPA: repositorios de Spring Data con JPQL");

    @ArchTest
    public static final ArchRule no_native_query_annotation = noMethods()
            .should().beAnnotatedWith("org.springframework.data.jpa.repository.NativeQuery")
            .allowEmptyShould(true)
            .because("las consultas se escriben en JPQL");

    @ArchTest
    public static final ArchRule repository_queries_are_jpql = methods()
            .that().areAnnotatedWith(QUERY)
            .should(new ArchCondition<JavaMethod>("declarar consultas JPQL (nativeQuery = false)") {
                @Override
                public void check(JavaMethod method, ConditionEvents events) {
                    Object nativeQuery = method.getAnnotationOfType(QUERY).get("nativeQuery").orElse(false);
                    if (Boolean.TRUE.equals(nativeQuery)) {
                        events.add(SimpleConditionEvent.violated(method, method.getFullName() + " usa nativeQuery = true"));
                    }
                }
            })
            .allowEmptyShould(true);

    @ArchTest
    public static final ArchRule no_entity_manager_or_hibernate_session = noClasses()
            .should().dependOnClassesThat().haveFullyQualifiedName("jakarta.persistence.EntityManager")
            .orShould().dependOnClassesThat().haveFullyQualifiedName("jakarta.persistence.EntityManagerFactory")
            .orShould().dependOnClassesThat().haveFullyQualifiedName("jakarta.persistence.PersistenceContext")
            .orShould().dependOnClassesThat().haveFullyQualifiedName("jakarta.persistence.PersistenceUnit")
            .orShould().dependOnClassesThat().haveFullyQualifiedName("jakarta.persistence.Persistence")
            .orShould().dependOnClassesThat().haveFullyQualifiedName("org.hibernate.Session")
            .orShould().dependOnClassesThat().haveFullyQualifiedName("org.hibernate.SessionFactory")
            .orShould().dependOnClassesThat().haveFullyQualifiedName("org.hibernate.StatelessSession")
            .allowEmptyShould(true)
            .because("Spring Data JPA es el único mecanismo de acceso a la persistencia relacional");
}
