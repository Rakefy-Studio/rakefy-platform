package com.rakefystudio.architecture.fixture.naming;

import org.springframework.stereotype.Component;

/** Infracción de control: dos dependencias del mismo tipo en un componente de Spring sin @Qualifier. */
@Component
public class UnqualifiedPaymentProviders {

    private final PaymentProviderPort stripePaymentProviderPort;
    private final PaymentProviderPort paypalPaymentProviderPort;

    public UnqualifiedPaymentProviders(PaymentProviderPort stripePaymentProviderPort,
            PaymentProviderPort paypalPaymentProviderPort) {
        this.stripePaymentProviderPort = stripePaymentProviderPort;
        this.paypalPaymentProviderPort = paypalPaymentProviderPort;
    }

    PaymentProviderPort providerFor(boolean stripe) {
        return stripe ? stripePaymentProviderPort : paypalPaymentProviderPort;
    }
}
