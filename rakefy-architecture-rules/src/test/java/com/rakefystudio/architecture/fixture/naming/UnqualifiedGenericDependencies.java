package com.rakefystudio.architecture.fixture.naming;

import org.springframework.stereotype.Component;

/** Infracción de control: dos dependencias del mismo tipo con argumentos genéricos distintos y sin @Qualifier. */
@Component
public class UnqualifiedGenericDependencies {

    private final NamingRepository<String> ordersNamingRepository;
    private final NamingRepository<Integer> invoicesNamingRepository;

    public UnqualifiedGenericDependencies(NamingRepository<String> ordersNamingRepository,
            NamingRepository<Integer> invoicesNamingRepository) {
        this.ordersNamingRepository = ordersNamingRepository;
        this.invoicesNamingRepository = invoicesNamingRepository;
    }

    String describe() {
        return ordersNamingRepository + " " + invoicesNamingRepository;
    }
}
