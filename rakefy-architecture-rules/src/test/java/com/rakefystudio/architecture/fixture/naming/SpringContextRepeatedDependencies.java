package com.rakefystudio.architecture.fixture.naming;

import org.springframework.test.context.BootstrapWith;
import org.springframework.test.context.support.DefaultTestContextBootstrapper;

/** Infracción de control: una prueba con contexto de Spring recibe dos dependencias del mismo tipo sin @Qualifier. */
@BootstrapWith(DefaultTestContextBootstrapper.class)
public class SpringContextRepeatedDependencies {

    private final PaymentProviderPort stripePaymentProviderPort;
    private final PaymentProviderPort paypalPaymentProviderPort;

    SpringContextRepeatedDependencies(PaymentProviderPort stripePaymentProviderPort,
            PaymentProviderPort paypalPaymentProviderPort) {
        this.stripePaymentProviderPort = stripePaymentProviderPort;
        this.paypalPaymentProviderPort = paypalPaymentProviderPort;
    }

    PaymentProviderPort providerFor(boolean stripe) {
        return stripe ? stripePaymentProviderPort : paypalPaymentProviderPort;
    }
}
