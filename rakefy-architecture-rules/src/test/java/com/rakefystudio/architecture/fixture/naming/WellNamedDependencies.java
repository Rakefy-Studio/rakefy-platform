package com.rakefystudio.architecture.fixture.naming;

import org.springframework.stereotype.Component;

/** Control: dependencia nombrada como su tipo en camelCase, que la regla debe aceptar. */
@Component
public class WellNamedDependencies {

    private final NamingDependency namingDependency;

    public WellNamedDependencies(NamingDependency namingDependency) {
        this.namingDependency = namingDependency;
    }

    NamingDependency namingDependency() {
        return namingDependency;
    }
}
