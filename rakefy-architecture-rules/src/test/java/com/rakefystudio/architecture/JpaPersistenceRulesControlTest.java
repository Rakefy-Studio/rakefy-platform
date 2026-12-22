package com.rakefystudio.architecture;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

/** Prueba de control: las reglas de persistencia deben detectar las infracciones deliberadas del paquete fixture. */
class JpaPersistenceRulesControlTest {

    @Test
    void detectsNativeQueryButAcceptsJpql() {
        assertThatThrownBy(() -> JpaPersistenceRules.repository_queries_are_jpql.check(ControlFixture.CLASSES))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("findAllNative")
                .hasMessageNotContaining("findAllJpql");
    }

    @Test
    void detectsEntityManagerUsage() {
        assertThatThrownBy(() -> JpaPersistenceRules.no_entity_manager_or_hibernate_session.check(ControlFixture.CLASSES))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("AssistantEntityManagerAdapter");
    }
}
