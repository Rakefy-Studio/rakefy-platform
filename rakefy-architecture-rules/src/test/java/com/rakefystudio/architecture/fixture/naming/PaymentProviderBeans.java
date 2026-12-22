package com.rakefystudio.architecture.fixture.naming;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

/**
 * Métodos {@code @Bean} con dependencias del mismo tipo: {@code qualifiedRouting} es correcto y
 * {@code unqualifiedRouting} es una infracción de control por no llevar @Qualifier. Los valores repetidos son libres.
 */
@Component
public class PaymentProviderBeans {

    @Bean
    String qualifiedRouting(@Qualifier("stripe") PaymentProviderPort stripePaymentProviderPort,
            @Qualifier("paypal") PaymentProviderPort paypalPaymentProviderPort, Duration connectTimeout,
            Duration readTimeout) {
        return stripePaymentProviderPort + " " + paypalPaymentProviderPort + " " + connectTimeout + " " + readTimeout;
    }

    @Bean
    String unqualifiedRouting(PaymentProviderPort stripePaymentProviderPort,
            PaymentProviderPort paypalPaymentProviderPort) {
        return stripePaymentProviderPort + " " + paypalPaymentProviderPort;
    }
}
