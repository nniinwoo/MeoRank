package com.meorang.api.collection.service;

import com.meorang.api.collection.domain.DataSource;
import com.meorang.api.collection.dto.CollectionInspectionResponse;
import com.meorang.api.collection.dto.CollectionInspectionResponse.ObservationSummary;
import com.meorang.api.collection.dto.CollectionInspectionResponse.RunSummary;
import com.meorang.api.collection.repository.CollectionRunRepository;
import com.meorang.api.collection.repository.DataSourceRepository;
import com.meorang.api.collection.repository.ObservationRepository;
import com.meorang.api.common.error.NotFoundException;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CollectionInspectionService {

    public static final String NAVER_BLOG_SOURCE_KEY = "naver-blog";

    private final DataSourceRepository dataSourceRepository;
    private final CollectionRunRepository collectionRunRepository;
    private final ObservationRepository observationRepository;

    public CollectionInspectionService(
        DataSourceRepository dataSourceRepository,
        CollectionRunRepository collectionRunRepository,
        ObservationRepository observationRepository
    ) {
        this.dataSourceRepository = dataSourceRepository;
        this.collectionRunRepository = collectionRunRepository;
        this.observationRepository = observationRepository;
    }

    public CollectionInspectionResponse inspectNaverBlog(int limit) {
        DataSource source = dataSourceRepository.findBySourceKey(NAVER_BLOG_SOURCE_KEY)
            .orElseThrow(() -> new NotFoundException(
                "네이버 블로그 데이터 출처가 준비되지 않았습니다."
            ));
        RunSummary latestRun = collectionRunRepository
            .findFirstByDataSourceSourceKeyOrderByStartedAtDesc(NAVER_BLOG_SOURCE_KEY)
            .map(RunSummary::from)
            .orElse(null);
        List<ObservationSummary> observations = observationRepository
            .findByDataSourceSourceKeyOrderByIdDesc(
                NAVER_BLOG_SOURCE_KEY,
                PageRequest.of(0, limit)
            )
            .stream()
            .map(ObservationSummary::from)
            .toList();

        return new CollectionInspectionResponse(
            source.getSourceKey(),
            source.getDisplayName(),
            observationRepository.countByDataSourceSourceKey(NAVER_BLOG_SOURCE_KEY),
            latestRun,
            observations
        );
    }
}
