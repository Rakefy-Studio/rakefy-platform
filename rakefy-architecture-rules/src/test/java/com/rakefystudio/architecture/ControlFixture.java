package com.rakefystudio.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** Infracciones deliberadas que las pruebas de control esperan que las reglas detecten. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class ControlFixture {

    /** Debe coincidir con {@code rakefy.architecture.root} de {@code src/test/resources/archunit.properties}. */
    static final String ROOT = "com.rakefystudio.architecture.fixture";

    static final JavaClasses CLASSES = new ClassFileImporter().importPackages(ROOT);
}
