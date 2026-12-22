package com.rakefystudio.architecture.fixture.naming;

import java.time.Duration;

import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

/**
 * Infracción de control: dependencias inyectadas con nombres libres.
 * La duración es un valor y puede llamarse libremente.
 */
@Component
public class MisnamedDependencies {

    private final NamingDependency dependency;
    private final Duration timeout;

    public MisnamedDependencies(NamingDependency dependency, Duration timeout) {
        this.dependency = dependency;
        this.timeout = timeout;
    }

    @Bean
    String describedDependency(NamingDependency other) {
        return other + " " + dependency + " " + timeout;
    }
}
