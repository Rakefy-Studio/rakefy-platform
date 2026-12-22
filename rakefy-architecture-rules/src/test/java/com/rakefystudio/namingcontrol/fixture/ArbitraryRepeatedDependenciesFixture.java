package com.rakefystudio.namingcontrol.fixture;

import com.rakefystudio.architecture.fixture.naming.PaymentProviderPort;

/** Infracción de control: fixture que Spring no gestiona con dependencias del mismo tipo de nombres libres. */
public class ArbitraryRepeatedDependenciesFixture {

    private final PaymentProviderPort first;
    private final PaymentProviderPort second;

    public ArbitraryRepeatedDependenciesFixture(PaymentProviderPort first, PaymentProviderPort second) {
        this.first = first;
        this.second = second;
    }

    PaymentProviderPort providerFor(boolean primary) {
        return primary ? first : second;
    }
}
