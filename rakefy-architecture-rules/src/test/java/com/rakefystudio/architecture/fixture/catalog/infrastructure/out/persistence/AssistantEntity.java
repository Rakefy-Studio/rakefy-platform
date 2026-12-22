package com.rakefystudio.architecture.fixture.catalog.infrastructure.out.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/** Infracción de control: entidad JPA fuera de persistence.entity. */
@Entity
public class AssistantEntity {

    @Id
    Long id;
}
