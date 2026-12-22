package com.rakefystudio.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

import java.lang.reflect.Executable;
import java.lang.reflect.Parameter;
import java.time.Clock;
import java.util.HashSet;
import java.util.Set;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaField;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Nombre de las dependencias inyectadas (docs/AGENTS.md §1): el parámetro del constructor o del método {@code @Bean}
 * y el campo que lo guarda se llaman como su tipo declarado en camelCase. Reciben dependencias los componentes de
 * Spring, las clases de prueba con contexto de Spring y los fixtures de prueba. Los valores (primitivos, texto,
 * colecciones, fechas, URI y enumerados) no son dependencias.
 *
 * <p>Lee los nombres de los parámetros del bytecode: el proyecto compila con {@code -parameters}. Se aplica también a
 * las pruebas, así que se importa con {@code ImportOption.DoNotIncludeJars}:
 * {@code @ArchTest static final ArchTests naming = ArchTests.in(DependencyNamingRules.class);}.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DependencyNamingRules {

    private static final String COMPONENT = "org.springframework.stereotype.Component";
    private static final String SPRING_TEST = "org.springframework.test.context.BootstrapWith";
    private static final String BEAN = "org.springframework.context.annotation.Bean";
    private static final String MAPSTRUCT_MAPPER = "org.mapstruct.Mapper";

    @ArchTest
    public static final ArchRule injected_dependencies_are_named_after_their_type = classes()
            .that(receiveInjectedDependencies())
            .should(nameInjectedDependenciesAfterTheirType())
            .allowEmptyShould(true)
            .because("toda dependencia inyectada se llama como su tipo en camelCase (docs/AGENTS.md §1)");

    private static DescribedPredicate<JavaClass> receiveInjectedDependencies() {
        return DescribedPredicate.describe("receive injected dependencies", javaClass ->
                !javaClass.isRecord() && !javaClass.isEnum() && !javaClass.isInterface()
                        && !javaClass.isAnonymousClass() && !javaClass.isInnerClass()
                        && !isMapStructImplementation(javaClass)
                        && (isAnnotated(javaClass, COMPONENT) || isAnnotated(javaClass, SPRING_TEST)
                                || isTestFixture(javaClass)));
    }

    private static ArchCondition<JavaClass> nameInjectedDependenciesAfterTheirType() {
        return new ArchCondition<>("name injected dependencies after their type in camelCase") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                Set<String> injectedTypes = new HashSet<>();
                for (var constructor : javaClass.getConstructors()) {
                    checkParameters(javaClass, constructor.reflect(), injectedTypes, events);
                }
                for (var method : javaClass.getMethods()) {
                    if (method.isAnnotatedWith(BEAN)) {
                        checkParameters(javaClass, method.reflect(), new HashSet<>(), events);
                    }
                }
                for (JavaField field : javaClass.getFields()) {
                    boolean instanceFinal = field.getModifiers().contains(JavaModifier.FINAL)
                            && !field.getModifiers().contains(JavaModifier.STATIC);
                    String expected = expectedName(field.getRawType().getSimpleName());
                    if (instanceFinal && injectedTypes.contains(field.getRawType().getName())
                            && !field.getName().equals(expected)) {
                        events.add(SimpleConditionEvent.violated(field, "%s: el campo %s debería llamarse %s"
                                .formatted(javaClass.getName(), field.getName(), expected)));
                    }
                }
            }
        };
    }

    private static void checkParameters(JavaClass owner, Executable executable, Set<String> injectedTypes,
            ConditionEvents events) {
        if (executable.isSynthetic()) {
            return;
        }
        for (Parameter parameter : executable.getParameters()) {
            Class<?> type = parameter.getType();
            if (isValue(type)) {
                continue;
            }
            injectedTypes.add(type.getName());
            String expected = expectedName(type.getSimpleName());
            if (!parameter.isNamePresent()) {
                events.add(SimpleConditionEvent.violated(owner, "%s: compila con -parameters para comprobar %s"
                        .formatted(owner.getName(), executable.getName())));
            } else if (!parameter.getName().equals(expected)) {
                events.add(SimpleConditionEvent.violated(owner, "%s: el parámetro %s de %s debería llamarse %s"
                        .formatted(owner.getName(), parameter.getName(), executable.getName(), expected)));
            }
        }
    }

    private static boolean isValue(Class<?> type) {
        if (type.isPrimitive() || type.isArray() || type.isEnum()) {
            return true;
        }
        String packageName = type.getPackageName();
        return packageName.equals("java.lang") || packageName.equals("java.net") || packageName.equals("java.util")
                || (packageName.equals("java.time") && type != Clock.class);
    }

    private static String expectedName(String simpleName) {
        return Character.toLowerCase(simpleName.charAt(0)) + simpleName.substring(1);
    }

    private static boolean isAnnotated(JavaClass javaClass, String annotation) {
        return javaClass.isAnnotatedWith(annotation) || javaClass.isMetaAnnotatedWith(annotation);
    }

    /** Fixtures de prueba ({@code ..fixture}); los de las pruebas de control de arquitectura infringen adrede. */
    private static boolean isTestFixture(JavaClass javaClass) {
        return javaClass.getPackageName().endsWith(".fixture") && javaClass.isTopLevelClass()
                && !javaClass.getPackageName().contains(".architecture.");
    }

    private static boolean isMapStructImplementation(JavaClass javaClass) {
        return javaClass.getRawInterfaces().stream().anyMatch(type -> type.isAnnotatedWith(MAPSTRUCT_MAPPER));
    }
}
