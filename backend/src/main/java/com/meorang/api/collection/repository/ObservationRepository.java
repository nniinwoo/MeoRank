package com.meorang.api.collection.repository;

import com.meorang.api.collection.domain.DataSource;
import com.meorang.api.collection.domain.Observation;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ObservationRepository extends JpaRepository<Observation, Long> {

    boolean existsByDataSourceAndExternalId(DataSource dataSource, String externalId);

    boolean existsByDataSourceAndFingerprint(DataSource dataSource, String fingerprint);

    long countByDataSource(DataSource dataSource);

    long countByDataSourceSourceKey(String sourceKey);

    @EntityGraph(attributePaths = "hairStyle")
    List<Observation> findByDataSourceSourceKeyOrderByIdDesc(
        String sourceKey,
        Pageable pageable
    );

    @EntityGraph(attributePaths = "hairStyle")
    List<Observation> findByObservedAtGreaterThanEqualAndObservedAtLessThan(
        OffsetDateTime windowStart,
        OffsetDateTime windowEnd
    );
}
