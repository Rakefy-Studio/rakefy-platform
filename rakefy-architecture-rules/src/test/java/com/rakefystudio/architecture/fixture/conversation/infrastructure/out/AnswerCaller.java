package com.rakefystudio.architecture.fixture.conversation.infrastructure.out;

import com.rakefystudio.architecture.fixture.generation.application.port.out.AnswerPort;

/** Infracción de control: conversation usa un puerto de salida de generation en lugar de su contrato. */
public class AnswerCaller {

    AnswerPort answerPort;
}
