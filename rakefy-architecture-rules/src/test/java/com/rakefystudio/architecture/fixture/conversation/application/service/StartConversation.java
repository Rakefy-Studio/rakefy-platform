package com.rakefystudio.architecture.fixture.conversation.application.service;

import com.rakefystudio.architecture.fixture.catalog.infrastructure.out.persistence.AssistantRecord;
import com.rakefystudio.architecture.fixture.catalog.domain.Assistant;

/** Infracción de control: conversation referencia la infraestructura interna de catalog en lugar de su contrato. */
public class StartConversation {

    AssistantRecord assistantRecord;

    Assistant assistant;
}
