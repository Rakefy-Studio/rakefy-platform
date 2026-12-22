package com.rakefystudio.namingcontrol.fixture;

import com.rakefystudio.architecture.fixture.naming.PaymentProviderPort;

/**
 * Control: fixture de prueba que Spring no gestiona. Vive en un paquete {@code ..fixture} fuera de
 * {@code ..architecture..}, como en un proyecto, para que la regla lo trate como fixture. Dos dependencias del mismo
 * tipo siguen {@code <calificador><Tipo>}, pero no necesitan @Qualifier.
 */
public class RepeatedDependenciesFixture {

    private final PaymentProviderPort stripePaymentProviderPort;
    private final PaymentProviderPort paypalPaymentProviderPort;

    public RepeatedDependenciesFixture(PaymentProviderPort stripePaymentProviderPort,
            PaymentProviderPort paypalPaymentProviderPort) {
        this.stripePaymentProviderPort = stripePaymentProviderPort;
        this.paypalPaymentProviderPort = paypalPaymentProviderPort;
    }

    PaymentProviderPort providerFor(boolean stripe) {
        return stripe ? stripePaymentProviderPort : paypalPaymentProviderPort;
    }
}
