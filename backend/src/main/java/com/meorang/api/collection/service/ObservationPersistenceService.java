package com.meorang.api.collection.service;

import com.meorang.api.collection.collector.CollectedObservation;
import com.meorang.api.collection.collector.CollectionRequest;
import com.meorang.api.collection.domain.CollectionRun;
import com.meorang.api.collection.domain.CollectionRunStatus;
import com.meorang.api.collection.domain.DataSource;
import com.meorang.api.collection.domain.Observation;
import com.meorang.api.collection.repository.CollectionRunRepository;
import com.meorang.api.collection.repository.ObservationRepository;
import com.meorang.api.style.domain.HairStyle;
import com.meorang.api.style.repository.HairStyleRepository;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ObservationPersistenceService {

    private static final int EXTERNAL_ID_MAX_LENGTH = 160;
    private static final int STYLE_SLUG_MAX_LENGTH = 80;
    private static final int CONTENT_MAX_LENGTH = 2000;
    private static final int SOURCE_URL_MAX_LENGTH = 1000;

    private final CollectionRunRepository collectionRunRepository;
    private final ObservationRepository observationRepository;
    private final HairStyleRepository hairStyleRepository;

    public ObservationPersistenceService(
        CollectionRunRepository collectionRunRepository,
        ObservationRepository observationRepository,
        HairStyleRepository hairStyleRepository
    ) {
        this.collectionRunRepository = collectionRunRepository;
        this.observationRepository = observationRepository;
        this.hairStyleRepository = hairStyleRepository;
    }

    @Transactional
    public CollectionResult persist(
        Long runId,
        CollectionRequest request,
        List<CollectedObservation> collected
    ) {
        CollectionRun run = collectionRunRepository.findById(runId)
            .orElseThrow(() -> new CollectionIngestionException(
                "수집 실행 이력을 찾을 수 없습니다."
            ));
        if (run.getStatus() != CollectionRunStatus.RUNNING) {
            throw new CollectionIngestionException("실행 중인 수집만 저장할 수 있습니다.");
        }
        if (collected == null) {
            throw new CollectionIngestionException(
                "수집기가 결과 목록을 반환하지 않았습니다."
            );
        }

        DataSource dataSource = run.getDataSource();
        Set<String> externalIdsInRun = new HashSet<>();
        Set<String> fingerprintsInRun = new HashSet<>();
        List<PreparedObservation> prepared = new ArrayList<>();
        int duplicateCount = 0;

        for (int index = 0; index < collected.size(); index++) {
            CollectedObservation item = collected.get(index);
            validate(item, index, request);

            String externalId = item.externalId().strip();
            String styleSlug = item.hairStyleSlug().strip();
            String fingerprint = ObservationFingerprint.create(
                styleSlug,
                item.observedAt(),
                item.contentText()
            );
            boolean duplicate = !externalIdsInRun.add(externalId)
                || !fingerprintsInRun.add(fingerprint)
                || observationRepository.existsByDataSourceAndExternalId(dataSource, externalId)
                || observationRepository.existsByDataSourceAndFingerprint(dataSource, fingerprint);
            if (duplicate) {
                duplicateCount++;
                continue;
            }

            int itemIndex = index;
            HairStyle hairStyle = hairStyleRepository.findBySlug(styleSlug)
                .orElseThrow(() -> validationError(
                    itemIndex,
                    "등록되지 않은 헤어스타일을 참조합니다."
                ));
            prepared.add(new PreparedObservation(
                hairStyle,
                externalId,
                fingerprint,
                item
            ));
        }

        List<Observation> observations = prepared.stream()
            .map(item -> new Observation(
                dataSource,
                run,
                item.hairStyle(),
                item.externalId(),
                item.fingerprint(),
                item.source().observedAt(),
                item.source().contentText(),
                normalizeSourceUrl(item.source().sourceUrl()),
                item.source().engagementCount(),
                item.source().sentiment()
            ))
            .toList();
        observationRepository.saveAll(observations);
        observationRepository.flush();

        run.complete(collected.size(), observations.size(), duplicateCount);
        return CollectionResult.from(run, false);
    }

    private void validate(
        CollectedObservation item,
        int index,
        CollectionRequest request
    ) {
        if (item == null) {
            throw validationError(index, "항목이 null입니다.");
        }
        if (item.externalId() == null || item.externalId().isBlank()) {
            throw validationError(index, "외부 데이터 식별자는 필수입니다.");
        }
        if (item.externalId().strip().length() > EXTERNAL_ID_MAX_LENGTH) {
            throw validationError(index, "외부 데이터 식별자가 허용 길이를 초과했습니다.");
        }
        if (item.hairStyleSlug() == null || item.hairStyleSlug().isBlank()) {
            throw validationError(index, "헤어스타일 slug는 필수입니다.");
        }
        if (item.hairStyleSlug().strip().length() > STYLE_SLUG_MAX_LENGTH) {
            throw validationError(index, "헤어스타일 slug가 허용 길이를 초과했습니다.");
        }
        if (item.contentText() == null || item.contentText().isBlank()) {
            throw validationError(index, "관측 내용은 필수입니다.");
        }
        if (item.contentText().length() > CONTENT_MAX_LENGTH) {
            throw validationError(index, "관측 내용이 허용 길이를 초과했습니다.");
        }
        if (item.sourceUrl() != null && item.sourceUrl().isBlank()) {
            throw validationError(index, "원문 URL은 비어 있을 수 없습니다.");
        }
        if (item.sourceUrl() != null
            && item.sourceUrl().strip().length() > SOURCE_URL_MAX_LENGTH) {
            throw validationError(index, "원문 URL이 허용 길이를 초과했습니다.");
        }
        if (item.observedAt() == null) {
            throw validationError(index, "관측 시각은 필수입니다.");
        }
        if (item.observedAt().isBefore(request.windowStart())
            || !item.observedAt().isBefore(request.windowEnd())) {
            throw validationError(index, "관측 시각이 수집 기간을 벗어났습니다.");
        }
        if (item.engagementCount() < 0) {
            throw validationError(index, "반응 수는 0 이상이어야 합니다.");
        }
        if (item.sentiment() == null) {
            throw validationError(index, "감정 값은 필수입니다.");
        }
    }

    private CollectionIngestionException validationError(int index, String reason) {
        return new CollectionIngestionException(
            "수집 결과 " + (index + 1) + "번째 항목이 유효하지 않습니다: " + reason
        );
    }

    private String normalizeSourceUrl(String sourceUrl) {
        return sourceUrl == null ? null : sourceUrl.strip();
    }

    private record PreparedObservation(
        HairStyle hairStyle,
        String externalId,
        String fingerprint,
        CollectedObservation source
    ) {
    }
}
