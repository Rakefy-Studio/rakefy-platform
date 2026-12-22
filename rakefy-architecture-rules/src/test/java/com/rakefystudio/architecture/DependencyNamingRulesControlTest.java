package com.rakefystudio.architecture;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.rakefystudio.architecture.fixture.naming.GenericDependencies;
import com.rakefystudio.architecture.fixture.naming.LombokNamedDependency;
import com.rakefystudio.architecture.fixture.naming.LombokQualifiedPaymentProviders;
import com.rakefystudio.architecture.fixture.naming.MetaQualifiedPaymentProviders;
import com.rakefystudio.architecture.fixture.naming.MisnamedPaymentProviderFields;
import com.rakefystudio.architecture.fixture.naming.MixedPaymentDependencies;
import com.rakefystudio.architecture.fixture.naming.PartiallyQualifiedPaymentProviders;
import com.rakefystudio.architecture.fixture.naming.PaymentProviderBeans;
import com.rakefystudio.architecture.fixture.naming.QualifiedPaymentProviders;
import com.rakefystudio.architecture.fixture.naming.RepeatedValueDependencies;
import com.rakefystudio.architecture.fixture.naming.SingleArbitraryPaymentProvider;
import com.rakefystudio.architecture.fixture.naming.SingleGenericDependency;
import com.rakefystudio.architecture.fixture.naming.SpringContextRepeatedDependencies;
import com.rakefystudio.architecture.fixture.naming.UnqualifiedGenericDependencies;
import com.rakefystudio.architecture.fixture.naming.UnqualifiedPaymentProviders;
import com.rakefystudio.architecture.fixture.naming.WellNamedDependencies;
import com.rakefystudio.namingcontrol.fixture.ArbitraryRepeatedDependenciesFixture;
import com.rakefystudio.namingcontrol.fixture.RepeatedDependenciesFixture;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import org.assertj.core.api.AbstractThrowableAssert;
import org.junit.jupiter.api.Test;

/** Prueba de control: la regla de nombres debe detectar las dependencias mal nombradas del paquete fixture. */
class DependencyNamingRulesControlTest {

    private static final String FIXTURE = ControlFixture.ROOT + ".naming";

    private static final ArchRule RULE = DependencyNamingRules.injected_dependencies_are_named_after_their_type;

    private final JavaClasses fixture = new ClassFileImporter().importPackages(FIXTURE);

    @Test
    void detectsConstructorParametersFieldsAndBeanParametersNotNamedAfterTheirType() {
        assertThatThrownBy(() -> DependencyNamingRules.injected_dependencies_are_named_after_their_type.check(fixture))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("el parámetro dependency de")
                .hasMessageContaining("el campo dependency debería llamarse namingDependency")
                .hasMessageContaining("el parámetro other de describedDependency debería llamarse namingDependency")
                .hasMessageNotContaining("timeout")
                .hasMessageNotContaining("WellNamedDependencies");
    }

    @Test
    void acceptsSingleDependencyNamedAfterItsType() {
        assertNoViolations(WellNamedDependencies.class, LombokNamedDependency.class);
    }

    @Test
    void rejectsArbitraryNameForSingleDependencyEvenWhenQualified() {
        assertViolations(SingleArbitraryPaymentProvider.class)
                .hasMessageContaining("el parámetro provider de " + SingleArbitraryPaymentProvider.class.getName()
                        + " debería llamarse paymentProviderPort")
                .hasMessageContaining("el campo provider debería llamarse paymentProviderPort");
    }

    @Test
    void acceptsRepeatedDependenciesWithQualifiedNamesAndQualifier() {
        assertNoViolations(QualifiedPaymentProviders.class, MetaQualifiedPaymentProviders.class);
    }

    @Test
    void requiresQualifierOnRepeatedDependenciesOfSpringComponents() {
        assertViolations(UnqualifiedPaymentProviders.class)
                .hasMessageContaining("el parámetro stripePaymentProviderPort de "
                        + UnqualifiedPaymentProviders.class.getName() + " necesita @Qualifier")
                .hasMessageContaining("el parámetro paypalPaymentProviderPort de "
                        + UnqualifiedPaymentProviders.class.getName() + " necesita @Qualifier")
                .hasMessageNotContaining("debería llamarse");
    }

    @Test
    void requiresQualifierOnEveryRepeatedDependency() {
        assertViolations(PartiallyQualifiedPaymentProviders.class)
                .hasMessageContaining("el parámetro paypalPaymentProviderPort de "
                        + PartiallyQualifiedPaymentProviders.class.getName() + " necesita @Qualifier")
                .hasMessageNotContaining("el parámetro stripePaymentProviderPort");
    }

    @Test
    void keepsIndividualRestrictionsWhenRepeatedAndSingleDependenciesAreMixed() {
        assertViolations(MixedPaymentDependencies.class)
                .hasMessageContaining("el parámetro fallback de " + MixedPaymentDependencies.class.getName()
                        + " debería llamarse <calificador>PaymentProviderPort")
                .hasMessageContaining("el parámetro dependency de " + MixedPaymentDependencies.class.getName()
                        + " debería llamarse namingDependency")
                .hasMessageContaining("el campo dependency debería llamarse namingDependency")
                .hasMessageNotContaining("el parámetro stripePaymentProviderPort")
                .hasMessageNotContaining("timeout")
                .hasMessageNotContaining("necesita @Qualifier");
    }

    @Test
    void requiresFieldsOfRepeatedDependenciesToMatchOneOfTheirParameters() {
        assertViolations(MisnamedPaymentProviderFields.class)
                .hasMessageContaining("el campo primaryProvider debería llamarse como uno de los parámetros de su tipo "
                        + "(paypalPaymentProviderPort, stripePaymentProviderPort)")
                .hasMessageNotContaining("el campo paypalPaymentProviderPort")
                .hasMessageNotContaining("el parámetro");
    }

    @Test
    void appliesTheExceptionToRepeatedDependenciesOfBeanMethods() {
        assertViolations(PaymentProviderBeans.class)
                .hasMessageContaining("el parámetro stripePaymentProviderPort de unqualifiedRouting necesita @Qualifier")
                .hasMessageContaining("el parámetro paypalPaymentProviderPort de unqualifiedRouting necesita @Qualifier")
                .hasMessageNotContaining(" de qualifiedRouting")
                .hasMessageNotContaining("Timeout");
    }

    @Test
    void requiresQualifierWhenSpringInjectsTheTestConstructor() {
        assertViolations(SpringContextRepeatedDependencies.class)
                .hasMessageContaining("el parámetro stripePaymentProviderPort de "
                        + SpringContextRepeatedDependencies.class.getName() + " necesita @Qualifier")
                .hasMessageContaining("el parámetro paypalPaymentProviderPort de "
                        + SpringContextRepeatedDependencies.class.getName() + " necesita @Qualifier");
    }

    @Test
    void acceptsRepeatedDependenciesWithoutQualifierInFixturesNotManagedBySpring() {
        assertNoViolations(RepeatedDependenciesFixture.class);
    }

    @Test
    void requiresQualifiedNamesOnRepeatedDependenciesOfFixturesNotManagedBySpring() {
        assertViolations(ArbitraryRepeatedDependenciesFixture.class)
                .hasMessageContaining("el parámetro first de " + ArbitraryRepeatedDependenciesFixture.class.getName()
                        + " debería llamarse <calificador>PaymentProviderPort")
                .hasMessageContaining("el parámetro second de " + ArbitraryRepeatedDependenciesFixture.class.getName()
                        + " debería llamarse <calificador>PaymentProviderPort")
                .hasMessageNotContaining("necesita @Qualifier");
    }

    @Test
    void keepsValuesFreeOfNamingEvenWhenRepeated() {
        assertNoViolations(RepeatedValueDependencies.class);
    }

    @Test
    void comparesGenericDependenciesByTheirTypeWithoutTypeArguments() {
        assertNoViolations(SingleGenericDependency.class, GenericDependencies.class);
        assertViolations(UnqualifiedGenericDependencies.class)
                .hasMessageContaining("el parámetro ordersNamingRepository de "
                        + UnqualifiedGenericDependencies.class.getName() + " necesita @Qualifier")
                .hasMessageContaining("el parámetro invoicesNamingRepository de "
                        + UnqualifiedGenericDependencies.class.getName() + " necesita @Qualifier");
    }

    @Test
    void detectsQualifiersThatLombokDoesNotCopyToTheGeneratedConstructor() {
        assertViolations(LombokQualifiedPaymentProviders.class)
                .hasMessageContaining("el parámetro stripePaymentProviderPort de "
                        + LombokQualifiedPaymentProviders.class.getName() + " necesita @Qualifier")
                .hasMessageContaining("con Lombok, escribe el constructor explícito")
                .hasMessageNotContaining("debería llamarse");
    }

    private static AbstractThrowableAssert<?, ? extends Throwable> assertViolations(Class<?> fixtureClass) {
        return assertThatThrownBy(() -> RULE.check(new ClassFileImporter().importClasses(fixtureClass)))
                .isInstanceOf(AssertionError.class);
    }

    private static void assertNoViolations(Class<?>... fixtureClasses) {
        assertThatCode(() -> RULE.check(new ClassFileImporter().importClasses(fixtureClasses)))
                .doesNotThrowAnyException();
    }
}
