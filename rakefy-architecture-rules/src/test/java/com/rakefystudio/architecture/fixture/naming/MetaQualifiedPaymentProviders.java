package com.rakefystudio.architecture.fixture.naming;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/** Control: un calificador propio meta-anotado con @Qualifier cuenta como @Qualifier. */
@Component
public class MetaQualifiedPaymentProviders {

    private final PaymentProviderPort stripePaymentProviderPort;
    private final PaymentProviderPort paypalPaymentProviderPort;

    public MetaQualifiedPaymentProviders(@StripeProvider PaymentProviderPort stripePaymentProviderPort,
            @Qualifier("paypal") PaymentProviderPort paypalPaymentProviderPort) {
        this.stripePaymentProviderPort = stripePaymentProviderPort;
        this.paypalPaymentProviderPort = paypalPaymentProviderPort;
    }

    PaymentProviderPort providerFor(boolean stripe) {
        return stripe ? stripePaymentProviderPort : paypalPaymentProviderPort;
    }
}
