package com.rakefystudio.architecture.fixture.catalog.infrastructure.out.persistence.adapter;

import jakarta.persistence.EntityManager;

/** Infracción de control: acceso a la persistencia con EntityManager en lugar de Spring Data JPA. */
public class AssistantEntityManagerAdapter {

    EntityManager entityManager;
}
