package com.meorang.api.collection.naver;

import com.meorang.api.collection.service.CollectionResult;
import com.meorang.api.collection.service.ObservationIngestionService;
import com.meorang.api.common.error.BadRequestException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class NaverBlogDailyCollectionService {

    public static final String SOURCE_KEY = "naver-blog";
    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final ObservationIngestionService ingestionService;
    private final NaverBlogObservationCollector collector;
    private final NaverBlogProperties properties;
    private final Clock clock;

    @Autowired
    public NaverBlogDailyCollectionService(
        ObservationIngestionService ingestionService,
        NaverBlogObservationCollector collector,
        NaverBlogProperties properties
    ) {
        this(ingestionService, collector, properties, Clock.system(SEOUL));
    }

    NaverBlogDailyCollectionService(
        ObservationIngestionService ingestionService,
        NaverBlogObservationCollector collector,
        NaverBlogProperties properties,
        Clock clock
    ) {
        this.ingestionService = ingestionService;
        this.collector = collector;
        this.properties = properties;
        this.clock = clock;
    }

    public CollectionResult collect(LocalDate targetDate) {
        if (targetDate == null) {
            throw new BadRequestException("수집 대상 날짜는 필수입니다.");
        }
        if (targetDate.isAfter(LocalDate.now(clock))) {
            throw new BadRequestException("미래 날짜의 블로그 문서는 수집할 수 없습니다.");
        }
        properties.validateForCollection();

        return ingestionService.ingest(
            SOURCE_KEY,
            properties.resolveRunKey(targetDate),
            targetDate.atStartOfDay(SEOUL).toOffsetDateTime(),
            targetDate.plusDays(1).atStartOfDay(SEOUL).toOffsetDateTime(),
            collector
        );
    }
}
