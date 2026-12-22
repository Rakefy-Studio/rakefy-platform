package com.rakefystudio.architecture.fixture.provider.infrastructure.out;

import com.rakefystudio.architecture.fixture.generation.application.port.out.AnswerPort;

/** Permitido: provider implementa un puerto de salida de generation. */
public class SimulatedAnswer implements AnswerPort {

    @Override
    public String answer(String question) {
        return question;
    }
}
