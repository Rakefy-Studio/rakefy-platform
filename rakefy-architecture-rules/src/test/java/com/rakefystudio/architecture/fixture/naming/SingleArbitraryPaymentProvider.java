package com.rakefystudio.architecture.fixture.naming;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/** Infracción de control: una única dependencia de su tipo se llama como él, aunque lleve @Qualifier. */
@Component
public class SingleArbitraryPaymentProvider {

    private final PaymentProviderPort provider;

    public SingleArbitraryPaymentProvider(@Qualifier("stripe") PaymentProviderPort provider) {
        this.provider = provider;
    }

    PaymentProviderPort provider() {
        return provider;
    }
}
