package com.rakefystudio.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

import java.lang.annotation.Annotation;
import java.lang.reflect.Executable;
import java.lang.reflect.Parameter;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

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
 * Nombre de las dependencias inyectadas (AGENTS.md §1): el parámetro del constructor o del método {@code @Bean} y el
 * campo que lo guarda se llaman como su tipo declarado en camelCase. Reciben dependencias los componentes de Spring,
 * las clases de prueba con contexto de Spring y los fixtures de prueba. Los valores (primitivos, texto, colecciones,
 * fechas, URI y enumerados) no son dependencias.
 *
 * <p>Excepción: si un mismo constructor o método {@code @Bean} recibe varias dependencias del mismo tipo declarado
 * (sin sus argumentos genéricos), cada una se llama {@code <calificador><Tipo>} ({@code stripePaymentProviderPort}) y,
 * cuando Spring hace la inyección, lleva {@code @Qualifier} o una anotación meta-anotada con él. El campo que guarda
 * una de ellas se llama como alguno de los parámetros de su tipo.
 *
 * <p>Lee los nombres y las anotaciones de los parámetros del bytecode: el proyecto compila con {@code -parameters}. Se
 * aplica también a las pruebas, así que se importa con {@code ImportOption.DoNotIncludeJars}:
 * {@code @ArchTest static final ArchTests naming = ArchTests.in(DependencyNamingRules.class);}.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DependencyNamingRules {

    private static final String COMPONENT = "org.springframework.stereotype.Component";
    private static final String SPRING_TEST = "org.springframework.test.context.BootstrapWith";
    private static final String BEAN = "org.springframework.context.annotation.Bean";
    private static final String QUALIFIER = "org.springframework.beans.factory.annotation.Qualifier";
    private static final String MAPSTRUCT_MAPPER = "org.mapstruct.Mapper";

    @ArchTest
    public static final ArchRule injected_dependencies_are_named_after_their_type = classes()
            .that(receiveInjectedDependencies())
            .should(nameInjectedDependenciesAfterTheirType())
            .allowEmptyShould(true)
            .because("toda dependencia inyectada se llama como su tipo en camelCase; si un constructor o método @Bean "
                    + "recibe varias del mismo tipo, <calificador><Tipo> con @Qualifier (AGENTS.md §1)");

    private static DescribedPredicate<JavaClass> receiveInjectedDependencies() {
        return DescribedPredicate.describe("receive injected dependencies", javaClass ->
                !javaClass.isRecord() && !javaClass.isEnum() && !javaClass.isInterface()
                        && !javaClass.isAnonymousClass() && !javaClass.isInnerClass()
                        && !isMapStructImplementation(javaClass)
                        && (isSpringManaged(javaClass) || isTestFixture(javaClass)));
    }

    private static ArchCondition<JavaClass> nameInjectedDependenciesAfterTheirType() {
        return new ArchCondition<>("name injected dependencies after their type in camelCase") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                boolean springManaged = isSpringManaged(javaClass);
                Map<String, Set<String>> fieldNamesByType = new HashMap<>();
                for (var constructor : javaClass.getConstructors()) {
                    checkParameters(javaClass, constructor.reflect(), springManaged, fieldNamesByType, events);
                }
                for (var method : javaClass.getMethods()) {
                    if (method.isAnnotatedWith(BEAN)) {
                        checkParameters(javaClass, method.reflect(), true, new HashMap<>(), events);
                    }
                }
                for (JavaField field : javaClass.getFields()) {
                    boolean instanceFinal = field.getModifiers().contains(JavaModifier.FINAL)
                            && !field.getModifiers().contains(JavaModifier.STATIC);
                    Set<String> fieldNames = fieldNamesByType.get(field.getRawType().getName());
                    if (instanceFinal && fieldNames != null && !fieldNames.contains(field.getName())) {
                        String expected = fieldNames.size() == 1 ? fieldNames.iterator().next()
                                : "como uno de los parámetros de su tipo (%s)".formatted(String.join(", ", fieldNames));
                        events.add(SimpleConditionEvent.violated(field, "%s: el campo %s debería llamarse %s"
                                .formatted(javaClass.getName(), field.getName(), expected)));
                    }
                }
            }
        };
    }

    /**
     * Agrupa los parámetros que son dependencias por su tipo declarado sin argumentos genéricos: un tipo con un único
     * parámetro sigue la regla general y uno repetido, la excepción de dependencias del mismo tipo.
     */
    private static void checkParameters(JavaClass owner, Executable executable, boolean springManaged,
            Map<String, Set<String>> fieldNamesByType, ConditionEvents events) {
        if (executable.isSynthetic()) {
            return;
        }
        Map<Class<?>, List<Parameter>> dependenciesByType = new LinkedHashMap<>();
        for (Parameter parameter : executable.getParameters()) {
            if (!isValue(parameter.getType())) {
                dependenciesByType.computeIfAbsent(parameter.getType(), type -> new ArrayList<>()).add(parameter);
            }
        }
        dependenciesByType.forEach((type, parameters) -> {
            for (Parameter parameter : parameters) {
                if (!parameter.isNamePresent()) {
                    events.add(SimpleConditionEvent.violated(owner, "%s: compila con -parameters para comprobar %s"
                            .formatted(owner.getName(), executable.getName())));
                } else if (parameters.size() == 1) {
                    checkSingleDependency(owner, executable, parameter, fieldNamesByType, events);
                } else {
                    checkRepeatedDependency(owner, executable, parameter, springManaged, fieldNamesByType, events);
                }
            }
        });
    }

    private static void checkSingleDependency(JavaClass owner, Executable executable, Parameter parameter,
            Map<String, Set<String>> fieldNamesByType, ConditionEvents events) {
        String expected = expectedName(parameter.getType().getSimpleName());
        fieldNamesByType.computeIfAbsent(parameter.getType().getName(), type -> new TreeSet<>()).add(expected);
        if (!parameter.getName().equals(expected)) {
            events.add(SimpleConditionEvent.violated(owner, "%s: el parámetro %s de %s debería llamarse %s"
                    .formatted(owner.getName(), parameter.getName(), executable.getName(), expected)));
        }
    }

    private static void checkRepeatedDependency(JavaClass owner, Executable executable, Parameter parameter,
            boolean springManaged, Map<String, Set<String>> fieldNamesByType, ConditionEvents events) {
        String typeName = parameter.getType().getSimpleName();
        fieldNamesByType.computeIfAbsent(parameter.getType().getName(), type -> new TreeSet<>()).add(parameter.getName());
        if (!isQualifiedName(parameter.getName(), typeName)) {
            events.add(SimpleConditionEvent.violated(owner,
                    "%s: el parámetro %s de %s debería llamarse <calificador>%s porque recibe varias dependencias de tipo %s"
                            .formatted(owner.getName(), parameter.getName(), executable.getName(), typeName, typeName)));
        }
        if (springManaged && !isQualified(parameter)) {
            events.add(SimpleConditionEvent.violated(owner,
                    "%s: el parámetro %s de %s necesita @Qualifier porque recibe varias dependencias de tipo %s "
                            .formatted(owner.getName(), parameter.getName(), executable.getName(), typeName)
                            + "(con Lombok, escribe el constructor explícito)"));
        }
    }

    /** {@code <calificador><Tipo>}: un prefijo en camelCase no vacío seguido del nombre simple del tipo. */
    private static boolean isQualifiedName(String name, String typeName) {
        return name.length() > typeName.length() && name.endsWith(typeName) && Character.isLowerCase(name.charAt(0));
    }

    /** {@code @Qualifier} directa o a través de una anotación propia meta-anotada con ella. */
    private static boolean isQualified(Parameter parameter) {
        return Arrays.stream(parameter.getAnnotations())
                .map(Annotation::annotationType)
                .anyMatch(type -> type.getName().equals(QUALIFIER) || Arrays.stream(type.getAnnotations())
                        .anyMatch(meta -> meta.annotationType().getName().equals(QUALIFIER)));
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

    /** Spring hace la inyección: componentes (también {@code @Configuration}) y pruebas con contexto de Spring. */
    private static boolean isSpringManaged(JavaClass javaClass) {
        return isAnnotated(javaClass, COMPONENT) || isAnnotated(javaClass, SPRING_TEST);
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
