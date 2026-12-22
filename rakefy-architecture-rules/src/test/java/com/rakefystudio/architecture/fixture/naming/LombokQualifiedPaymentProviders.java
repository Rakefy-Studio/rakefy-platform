package com.rakefystudio.architecture.fixture.naming;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/**
 * Infracción de control: Lombok no copia @Qualifier de los campos a los parámetros del constructor que genera, así que
 * Spring no recibiría los calificadores. Con dependencias del mismo tipo se escribe el constructor explícito.
 */
@Component
@RequiredArgsConstructor
public class LombokQualifiedPaymentProviders {

    @Qualifier("stripe")
    private final PaymentProviderPort stripePaymentProviderPort;
    @Qualifier("paypal")
    private final PaymentProviderPort paypalPaymentProviderPort;

    PaymentProviderPort providerFor(boolean stripe) {
        return stripe ? stripePaymentProviderPort : paypalPaymentProviderPort;
    }
}
