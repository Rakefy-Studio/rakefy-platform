package com.rakefystudio.architecture.fixture.naming;

import java.net.URI;
import java.time.Duration;

import org.springframework.stereotype.Component;

/** Control: valores repetidos con nombres libres y sin @Qualifier, que la regla debe aceptar. */
@Component
public class RepeatedValueDependencies {

    private final Duration connectTimeout;
    private final Duration readTimeout;
    private final URI primaryEndpoint;
    private final URI backupEndpoint;

    public RepeatedValueDependencies(Duration connectTimeout, Duration readTimeout, URI primaryEndpoint,
            URI backupEndpoint) {
        this.connectTimeout = connectTimeout;
        this.readTimeout = readTimeout;
        this.primaryEndpoint = primaryEndpoint;
        this.backupEndpoint = backupEndpoint;
    }

    String describe() {
        return connectTimeout + " " + readTimeout + " " + primaryEndpoint + " " + backupEndpoint;
    }
}
