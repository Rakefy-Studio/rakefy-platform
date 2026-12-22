package com.rakefystudio.architecture.fixture.catalog.domain;

import com.rakefystudio.architecture.fixture.conversation.application.port.in.ConversationQuery;
import jakarta.persistence.LockModeType;

/** Infracciones de control: el dominio usa JPA y catalog depende de conversation (ciclo). */
public class Assistant {

    LockModeType lockMode;

    ConversationQuery conversations;
}
