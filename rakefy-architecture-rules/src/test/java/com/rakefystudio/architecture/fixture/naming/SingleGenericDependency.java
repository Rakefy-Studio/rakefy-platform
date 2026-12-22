package com.rakefystudio.architecture.fixture.naming;

import org.springframework.stereotype.Component;

/** Control: una dependencia genérica única se llama como su tipo sin los argumentos genéricos. */
@Component
public class SingleGenericDependency {

    private final NamingRepository<String> namingRepository;

    public SingleGenericDependency(NamingRepository<String> namingRepository) {
        this.namingRepository = namingRepository;
    }

    NamingRepository<String> namingRepository() {
        return namingRepository;
    }
}
