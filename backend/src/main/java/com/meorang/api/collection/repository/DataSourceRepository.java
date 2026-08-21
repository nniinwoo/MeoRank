package com.meorang.api.collection.repository;

import com.meorang.api.collection.domain.DataSource;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DataSourceRepository extends JpaRepository<DataSource, Long> {

    Optional<DataSource> findBySourceKey(String sourceKey);
}
