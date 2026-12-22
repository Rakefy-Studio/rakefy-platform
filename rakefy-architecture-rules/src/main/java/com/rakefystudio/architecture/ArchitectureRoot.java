package com.rakefystudio.architecture;

import com.tngtech.archunit.ArchConfiguration;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Paquete raíz del proyecto que se comprueba. Se declara en {@code src/test/resources/archunit.properties} con la clave
 * {@value #PROPERTY}, o con la propiedad de sistema {@code -Darchunit.rakefy.architecture.root=...}.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ArchitectureRoot {

    public static final String PROPERTY = "rakefy.architecture.root";

    public static String get() {
        String root = ArchConfiguration.get().getPropertyOrDefault(PROPERTY, "").strip();
        if (root.isEmpty()) {
            throw new IllegalStateException("Declara el paquete raíz del proyecto en src/test/resources/archunit.properties: "
                    + PROPERTY + "=com.rakefystudio.<proyecto>");
        }
        return root;
    }
}
