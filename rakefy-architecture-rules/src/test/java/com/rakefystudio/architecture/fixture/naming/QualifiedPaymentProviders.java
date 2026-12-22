package com.rakefystudio.architecture.fixture.naming;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/** Control: dos dependencias del mismo tipo con nombres <calificador><Tipo> y @Qualifier, que la regla debe aceptar. */
@Component
public class QualifiedPaymentProviders {

    private final PaymentProviderPort stripePaymentProviderPort;
    private final PaymentProviderPort paypalPaymentProviderPort;

    public QualifiedPaymentProviders(
            @Qualifier("stripe") PaymentProviderPort stripePaymentProviderPort,
            @Qualifier("paypal") PaymentProviderPort paypalPaymentProviderPort) {
        this.stripePaymentProviderPort = stripePaymentProviderPort;
        this.paypalPaymentProviderPort = paypalPaymentProviderPort;
    }

    PaymentProviderPort providerFor(boolean stripe) {
        return stripe ? stripePaymentProviderPort : paypalPaymentProviderPort;
    }
}
