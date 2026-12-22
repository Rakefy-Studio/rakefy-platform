package com.rakefystudio.architecture.fixture.naming;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Control: el constructor que genera Lombok nombra el parámetro como el campo, y la regla debe aceptarlo. */
@Component
@RequiredArgsConstructor
public class LombokNamedDependency {

    private final NamingDependency namingDependency;

    NamingDependency namingDependency() {
        return namingDependency;
    }
}
