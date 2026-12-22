package com.rakefystudio.architecture.fixture.catalog.infrastructure.mapper.helper;

/** Infracción de control: helper con el constructor público implícito. */
public final class AssistantCodeHelper {

    public static String normalize(String code) {
        return code.strip();
    }
}
