package com.rakefystudio.architecture;

import static com.tngtech.archunit.base.DescribedPredicate.alwaysTrue;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiPredicate;

import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

/**
 * Límites entre los módulos de un proyecto ({@code <raíz>.<módulo>}): dependencias permitidas, contrato entre módulos
 * ({@code application.port.in} y {@code domain}) y ausencia de ciclos. El mapa de módulos es propio de cada proyecto:
 *
 * <pre>{@code
 * private static final ModuleRules MODULES = ModuleRules.forRoot("com.rakefystudio.studio")
 *         .universalModule("access")
 *         .module("catalog")
 *         .module("conversation", "catalog")
 *         .outboundPortImplementer("provider", "generation")
 *         .build();
 *
 * @ArchTest static final ArchRule modules_depend_only_on_allowed_modules = MODULES.modulesDependOnlyOnAllowedModules();
 * }</pre>
 *
 * <p>Los paquetes de primer nivel que no se declaran como módulo no se comprueban, salvo en la regla de ciclos.
 */
public final class ModuleRules {

    private final String root;
    private final String sharedModule;
    private final String compositionModule;
    private final Set<String> universalModules;
    private final Map<String, Set<String>> allowedDependencies;
    private final Map<String, Set<String>> outboundPortImplementers;

    private ModuleRules(Builder builder) {
        this.root = builder.root;
        this.sharedModule = builder.sharedModule;
        this.compositionModule = builder.compositionModule;
        this.universalModules = Set.copyOf(builder.universalModules);
        Map<String, Set<String>> allowed = new HashMap<>(builder.allowedDependencies);
        allowed.put(builder.sharedModule, Set.of());
        this.allowedDependencies = Map.copyOf(allowed);
        this.outboundPortImplementers = Map.copyOf(builder.outboundPortImplementers);
    }

    public static Builder forRoot(String root) {
        return new Builder(root);
    }

    public ArchRule modulesDependOnlyOnAllowedModules() {
        return crossModuleRule("depender solo de los módulos permitidos",
                (from, to) -> to.equals(sharedModule)
                        || (universalModules.contains(to) && !from.equals(sharedModule))
                        || allowedDependencies.getOrDefault(from, Set.of()).contains(to),
                (from, to, target) -> true);
    }

    public ArchRule modulesAccessEachOtherOnlyThroughUseCasesAndDomain() {
        return crossModuleRule("acceder a otros módulos solo por sus casos de uso (application.port.in) y su dominio",
                (from, to) -> true,
                (from, to, target) -> to.equals(sharedModule) || isContract(target, to)
                        || (isPort(target, to, "out")
                                && outboundPortImplementers.getOrDefault(from, Set.of()).contains(to)));
    }

    public ArchRule modulesAreFreeOfCycles() {
        // La infraestructura transversal compone los módulos y sus adaptadores usan sus convenciones (p. ej.
        // MapStructConfig o ApiExceptionHandler): esa dependencia no forma un ciclo real entre módulos.
        return slices().matching(root + ".(*)..").should().beFreeOfCycles()
                .ignoreDependency(alwaysTrue(), resideInAPackage(root + "." + compositionModule + ".."))
                .allowEmptyShould(true);
    }

    /**
     * Un módulo organizado por funcionalidades ({@code <módulo>.<funcionalidad>.<capas>}) no usa la infraestructura de
     * otra funcionalidad del mismo módulo; entre ellas solo se usan casos de uso, puertos y dominio.
     */
    public ArchRule featuresDoNotUseEachOtherInfrastructure(String module) {
        String modulePackage = root + "." + module;
        return classes().that().resideInAPackage(modulePackage + "..")
                .should(new ArchCondition<JavaClass>("no usar la infraestructura de otra funcionalidad de " + module) {
                    @Override
                    public void check(JavaClass origin, ConditionEvents events) {
                        String feature = segmentsWithin(origin, module).getFirst();
                        for (Dependency dependency : origin.getDirectDependenciesFromSelf()) {
                            JavaClass target = dependency.getTargetClass().getBaseComponentType();
                            if (!isInPackage(target, modulePackage)) {
                                continue;
                            }
                            List<String> targetSegments = segmentsWithin(target, module);
                            if (!targetSegments.getFirst().equals(feature) && targetSegments.contains("infrastructure")) {
                                events.add(SimpleConditionEvent.violated(dependency, dependency.getDescription()));
                            }
                        }
                    }
                })
                .allowEmptyShould(true);
    }

    public ArchRule featuresAreFreeOfCycles(String module) {
        return slices().matching(root + "." + module + ".(*)..").should().beFreeOfCycles().allowEmptyShould(true);
    }

    private ArchRule crossModuleRule(String description, BiPredicate<String, String> moduleAllowed,
            TargetAllowed targetAllowed) {
        return classes().that().resideInAPackage(root + "..")
                .should(new ArchCondition<JavaClass>(description) {
                    @Override
                    public void check(JavaClass origin, ConditionEvents events) {
                        Optional<String> from = moduleOf(origin);
                        if (from.isEmpty() || from.get().equals(compositionModule)) {
                            return;
                        }
                        for (Dependency dependency : origin.getDirectDependenciesFromSelf()) {
                            JavaClass target = dependency.getTargetClass().getBaseComponentType();
                            Optional<String> to = moduleOf(target);
                            if (to.isEmpty() || to.equals(from)) {
                                continue;
                            }
                            // La infraestructura de un módulo puede usar la configuración transversal (p. ej. MapStructConfig)
                            if (to.get().equals(compositionModule)
                                    && segmentsWithin(origin, from.get()).contains("infrastructure")) {
                                continue;
                            }
                            if (!moduleAllowed.test(from.get(), to.get())
                                    || !targetAllowed.test(from.get(), to.get(), target)) {
                                events.add(SimpleConditionEvent.violated(dependency, dependency.getDescription()));
                            }
                        }
                    }
                })
                .allowEmptyShould(true);
    }

    /** Contrato de un módulo: cualquier {@code application.port.in} o {@code domain} dentro de él. */
    private boolean isContract(JavaClass target, String module) {
        return segmentsWithin(target, module).contains("domain") || isPort(target, module, "in");
    }

    /** Clase de {@code application.port.<direction>} dentro del módulo. */
    private boolean isPort(JavaClass target, String module, String direction) {
        List<String> segments = segmentsWithin(target, module);
        for (int i = 0; i + 2 < segments.size(); i++) {
            if (segments.get(i).equals("application") && segments.get(i + 1).equals("port")
                    && segments.get(i + 2).equals(direction)) {
                return true;
            }
        }
        return false;
    }

    /** Segmentos del paquete por debajo de {@code <raíz>.<módulo>}. */
    private List<String> segmentsWithin(JavaClass javaClass, String module) {
        String prefix = root + "." + module + ".";
        String packageName = javaClass.getPackageName();
        return packageName.startsWith(prefix) ? List.of(packageName.substring(prefix.length()).split("\\.")) : List.of("");
    }

    private Optional<String> moduleOf(JavaClass javaClass) {
        String packageName = javaClass.getPackageName();
        if (!packageName.startsWith(root + ".")) {
            return Optional.empty();
        }
        String module = packageName.substring(root.length() + 1).split("\\.")[0];
        boolean known = module.equals(compositionModule) || allowedDependencies.containsKey(module);
        return known ? Optional.of(module) : Optional.empty();
    }

    private static boolean isInPackage(JavaClass javaClass, String packageName) {
        String name = javaClass.getPackageName();
        return name.equals(packageName) || name.startsWith(packageName + ".");
    }

    @FunctionalInterface
    private interface TargetAllowed {

        boolean test(String fromModule, String toModule, JavaClass target);
    }

    public static final class Builder {

        private final String root;
        private String sharedModule = "shared";
        private String compositionModule = "infrastructure";
        private final Set<String> universalModules = new HashSet<>();
        private final Map<String, Set<String>> allowedDependencies = new HashMap<>();
        private final Map<String, Set<String>> outboundPortImplementers = new HashMap<>();

        private Builder(String root) {
            this.root = root;
        }

        /** Vocabulario base, accesible desde cualquier módulo y sin dependencias ({@code shared} por defecto). */
        public Builder sharedModule(String module) {
            this.sharedModule = module;
            return this;
        }

        /**
         * Configuración transversal en la raíz ({@code infrastructure} por defecto): compone todos los módulos y la
         * infraestructura de cualquier módulo puede usarla.
         */
        public Builder compositionModule(String module) {
            this.compositionModule = module;
            return this;
        }

        /** Módulo que pueden usar todos los demás salvo {@code shared}, p. ej. el control de acceso. */
        public Builder universalModule(String module, String... allowedDependencies) {
            universalModules.add(module);
            return module(module, allowedDependencies);
        }

        /** Módulo y los módulos de los que puede depender, además de {@code shared} y los universales. */
        public Builder module(String module, String... allowedDependencies) {
            this.allowedDependencies.put(module, Set.of(allowedDependencies));
            return this;
        }

        /**
         * Excepción al acceso por casos de uso y dominio: los adaptadores de {@code module} implementan los puertos de
         * salida de {@code targetModules}.
         */
        public Builder outboundPortImplementer(String module, String... targetModules) {
            outboundPortImplementers.put(module, Set.of(targetModules));
            return this;
        }

        public ModuleRules build() {
            return new ModuleRules(this);
        }
    }
}
