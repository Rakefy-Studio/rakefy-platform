package com.rakefystudio.architecture;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

/** Prueba de control: las reglas de ubicación deben detectar las infracciones deliberadas del paquete fixture. */
class ComponentPlacementRulesControlTest {

    @Test
    void detectsJpaEntityOutsideEntityPackage() {
        assertThatThrownBy(() -> ComponentPlacementRules.jpa_entities_live_in_entity_package.check(ControlFixture.CLASSES))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("persistence.AssistantEntity");
    }

    @Test
    void detectsHelperWithPublicConstructor() {
        assertThatThrownBy(() -> ComponentPlacementRules.helper_classes_have_no_public_constructor.check(ControlFixture.CLASSES))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("AssistantCodeHelper");
    }
}
