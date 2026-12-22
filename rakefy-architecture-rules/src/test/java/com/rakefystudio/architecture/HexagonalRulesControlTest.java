package com.rakefystudio.architecture;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

/** Prueba de control: las reglas hexagonales deben detectar las infracciones deliberadas del paquete fixture. */
class HexagonalRulesControlTest {

    @Test
    void detectsDomainDependingOnFrameworks() {
        assertThatThrownBy(() -> HexagonalRules.domain_is_pure_java.check(ControlFixture.CLASSES))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("jakarta.persistence.LockModeType");
    }
}
