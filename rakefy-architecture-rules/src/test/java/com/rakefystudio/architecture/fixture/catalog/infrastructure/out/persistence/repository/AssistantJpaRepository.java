package com.rakefystudio.architecture.fixture.catalog.infrastructure.out.persistence.repository;

import java.util.List;

import com.rakefystudio.architecture.fixture.catalog.infrastructure.out.persistence.AssistantEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

/** Infracción de control: consulta nativa. La consulta JPQL es correcta. */
public interface AssistantJpaRepository extends Repository<AssistantEntity, Long> {

    @Query(value = "select * from assistants", nativeQuery = true)
    List<AssistantEntity> findAllNative();

    @Query("select a from AssistantEntity a")
    List<AssistantEntity> findAllJpql();
}
