package com.rakefystudio.architecture;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;

/** Prueba de control: la regla de nombres debe detectar las dependencias mal nombradas del paquete fixture. */
class DependencyNamingRulesControlTest {

    private static final String FIXTURE = ControlFixture.ROOT + ".naming";

    private final JavaClasses fixture = new ClassFileImporter().importPackages(FIXTURE);

    @Test
    void detectsConstructorParametersFieldsAndBeanParametersNotNamedAfterTheirType() {
        assertThatThrownBy(() -> DependencyNamingRules.injected_dependencies_are_named_after_their_type.check(fixture))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("el parámetro dependency de")
                .hasMessageContaining("el campo dependency debería llamarse namingDependency")
                .hasMessageContaining("el parámetro other de describedDependency debería llamarse namingDependency")
                .hasMessageNotContaining("timeout")
                .hasMessageNotContaining("WellNamedDependencies");
    }
}
