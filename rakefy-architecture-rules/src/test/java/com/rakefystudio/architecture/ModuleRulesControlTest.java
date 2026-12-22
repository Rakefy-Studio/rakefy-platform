package com.rakefystudio.architecture;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

/** Prueba de control: las reglas de módulos deben detectar las infracciones deliberadas del paquete fixture. */
class ModuleRulesControlTest {

    private final ModuleRules moduleRules = ModuleRules.forRoot(ControlFixture.ROOT)
            .module("catalog")
            .module("conversation", "catalog")
            .module("generation", "catalog", "conversation")
            .module("provider", "generation")
            .outboundPortImplementer("provider", "generation")
            .build();

    @Test
    void detectsCrossModuleReferenceOutsideUseCasesAndDomain() {
        assertThatThrownBy(() -> moduleRules.modulesAccessEachOtherOnlyThroughUseCasesAndDomain().check(ControlFixture.CLASSES))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("conversation.application.service.StartConversation")
                .hasMessageContaining("catalog.infrastructure.out.persistence.AssistantRecord")
                .hasMessageNotContaining("<" + ControlFixture.ROOT + ".catalog.domain.Assistant>");
    }

    @Test
    void onlyDeclaredImplementersMayImplementOutboundPortsOfOtherModules() {
        assertThatThrownBy(() -> moduleRules.modulesAccessEachOtherOnlyThroughUseCasesAndDomain().check(ControlFixture.CLASSES))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("conversation.infrastructure.out.AnswerCaller")
                .hasMessageNotContaining("provider.infrastructure.out.SimulatedAnswer");
    }

    @Test
    void detectsDependencyOnModuleNotAllowed() {
        assertThatThrownBy(() -> moduleRules.modulesDependOnlyOnAllowedModules().check(ControlFixture.CLASSES))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("catalog.domain.Assistant")
                .hasMessageContaining("conversation.application.port.in.ConversationQuery");
    }

    @Test
    void detectsCycleBetweenModules() {
        assertThatThrownBy(() -> moduleRules.modulesAreFreeOfCycles().check(ControlFixture.CLASSES))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("Cycle detected");
    }
}
