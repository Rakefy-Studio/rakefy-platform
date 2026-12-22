package com.rakefystudio.architecture.fixture.naming;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/** Infracción de control: parámetros del mismo tipo bien nombrados guardados en un campo con otro nombre. */
@Component
public class MisnamedPaymentProviderFields {

    private final PaymentProviderPort primaryProvider;
    private final PaymentProviderPort paypalPaymentProviderPort;

    public MisnamedPaymentProviderFields(@Qualifier("stripe") PaymentProviderPort stripePaymentProviderPort,
            @Qualifier("paypal") PaymentProviderPort paypalPaymentProviderPort) {
        this.primaryProvider = stripePaymentProviderPort;
        this.paypalPaymentProviderPort = paypalPaymentProviderPort;
    }

    PaymentProviderPort providerFor(boolean stripe) {
        return stripe ? primaryProvider : paypalPaymentProviderPort;
    }
}
