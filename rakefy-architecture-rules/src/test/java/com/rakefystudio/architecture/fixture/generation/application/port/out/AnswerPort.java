package com.rakefystudio.architecture.fixture.generation.application.port.out;

/** Puerto de salida de generation que solo el módulo provider puede implementar. */
public interface AnswerPort {

    String answer(String question);
}
