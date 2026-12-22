package com.rakefystudio.architecture.fixture.naming;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/**
 * Control: los argumentos genéricos no cambian el tipo declarado. Dos dependencias del mismo tipo con argumentos
 * distintos siguen la excepción de dependencias del mismo tipo.
 */
@Component
public class GenericDependencies {

    private final NamingRepository<String> ordersNamingRepository;
    private final NamingRepository<Integer> invoicesNamingRepository;

    public GenericDependencies(@Qualifier("orders") NamingRepository<String> ordersNamingRepository,
            @Qualifier("invoices") NamingRepository<Integer> invoicesNamingRepository) {
        this.ordersNamingRepository = ordersNamingRepository;
        this.invoicesNamingRepository = invoicesNamingRepository;
    }

    String describe() {
        return ordersNamingRepository + " " + invoicesNamingRepository;
    }
}
