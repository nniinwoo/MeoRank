package com.meorang.api.collection.repository;

import com.meorang.api.collection.domain.CollectionRun;
import com.meorang.api.collection.domain.DataSource;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CollectionRunRepository extends JpaRepository<CollectionRun, Long> {

    Optional<CollectionRun> findByDataSourceAndRunKey(DataSource dataSource, String runKey);

    Optional<CollectionRun> findByDataSourceSourceKeyAndRunKey(String sourceKey, String runKey);

    Optional<CollectionRun> findFirstByDataSourceSourceKeyOrderByStartedAtDesc(String sourceKey);

    long countByDataSource(DataSource dataSource);
}
