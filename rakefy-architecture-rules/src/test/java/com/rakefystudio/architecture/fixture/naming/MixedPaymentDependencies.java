package com.rakefystudio.architecture.fixture.naming;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/**
 * Infracciones de control: dependencias del mismo tipo junto a dependencias de tipo único. La repetida {@code fallback}
 * no sigue {@code <calificador><Tipo>} y la única {@code dependency} no se llama como su tipo; la duración es un valor.
 */
@Component
public class MixedPaymentDependencies {

    private final PaymentProviderPort stripePaymentProviderPort;
    private final PaymentProviderPort fallback;
    private final NamingDependency dependency;
    private final Duration timeout;

    public MixedPaymentDependencies(@Qualifier("stripe") PaymentProviderPort stripePaymentProviderPort,
            @Qualifier("paypal") PaymentProviderPort fallback, NamingDependency dependency, Duration timeout) {
        this.stripePaymentProviderPort = stripePaymentProviderPort;
        this.fallback = fallback;
        this.dependency = dependency;
        this.timeout = timeout;
    }

    String describe() {
        return stripePaymentProviderPort + " " + fallback + " " + dependency + " " + timeout;
    }
}
