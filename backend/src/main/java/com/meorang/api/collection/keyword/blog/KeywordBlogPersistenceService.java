package com.meorang.api.collection.keyword.blog;

import com.meorang.api.collection.domain.CollectionRun;
import com.meorang.api.collection.domain.CollectionRunStatus;
import com.meorang.api.collection.keyword.domain.SearchKeywordGroup;
import com.meorang.api.collection.keyword.repository.SearchKeywordGroupRepository;
import com.meorang.api.collection.keyword.repository.SearchKeywordRepository;
import com.meorang.api.collection.repository.CollectionRunRepository;
import com.meorang.api.collection.service.CollectionIngestionException;
import com.meorang.api.collection.service.CollectionResult;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class KeywordBlogPersistenceService {

    private static final int EXTERNAL_ID_MAX_LENGTH = 160;
    private static final int GROUP_KEY_MAX_LENGTH = 80;
    private static final int KEYWORD_MAX_LENGTH = 120;
    private static final int CONTENT_MAX_LENGTH = 2000;
    private static final int SOURCE_URL_MAX_LENGTH = 1000;

    private final CollectionRunRepository runRepository;
    private final SearchKeywordGroupRepository groupRepository;
    private final SearchKeywordRepository keywordRepository;
    private final KeywordBlogResultRepository resultRepository;

    public KeywordBlogPersistenceService(
        CollectionRunRepository runRepository,
        SearchKeywordGroupRepository groupRepository,
        SearchKeywordRepository keywordRepository,
        KeywordBlogResultRepository resultRepository
    ) {
        this.runRepository = runRepository;
        this.groupRepository = groupRepository;
        this.keywordRepository = keywordRepository;
        this.resultRepository = resultRepository;
    }

    @Transactional
    public CollectionResult persist(
        Long runId,
        LocalDate startDate,
        LocalDate endDate,
        List<CollectedKeywordBlogResult> collected
    ) {
        CollectionRun run = runRepository.findById(runId)
            .orElseThrow(() -> new CollectionIngestionException(
                "수집 실행 이력을 찾을 수 없습니다."
            ));
        if (run.getStatus() != CollectionRunStatus.RUNNING) {
            throw new CollectionIngestionException("실행 중인 수집만 저장할 수 있습니다.");
        }
        if (collected == null) {
            throw new CollectionIngestionException("키워드 수집 결과가 null입니다.");
        }

        Set<String> identities = new HashSet<>();
        Set<String> fingerprints = new HashSet<>();
        List<KeywordBlogResult> results = new ArrayList<>();
        int duplicateCount = 0;
        for (int index = 0; index < collected.size(); index++) {
            CollectedKeywordBlogResult item = collected.get(index);
            validate(item, index, startDate, endDate);
            int itemIndex = index;
            SearchKeywordGroup group = groupRepository
                .findByGroupKey(item.keywordGroupKey().strip())
                .orElseThrow(() -> validationError(
                    itemIndex, "등록되지 않은 키워드 그룹입니다."
                ));
            if (!keywordRepository.existsByKeywordGroupAndKeyword(
                group, item.matchedKeyword().strip()
            )) {
                throw validationError(index, "그룹에 등록되지 않은 검색어입니다.");
            }

            String externalId = item.externalId().strip();
            String contentText = item.contentText().strip();
            String fingerprint = KeywordBlogFingerprint.create(contentText);
            String identity = group.getId() + "|" + externalId;
            if (!identities.add(identity)
                || !fingerprints.add(group.getId() + "|" + fingerprint)
                || resultRepository.existsByKeywordGroupAndExternalId(group, externalId)
                || resultRepository.existsByKeywordGroupAndContentFingerprint(
                    group,
                    fingerprint
                )) {
                duplicateCount++;
                continue;
            }
            results.add(new KeywordBlogResult(
                run,
                group,
                externalId,
                item.matchedKeyword().strip(),
                item.publishedOn(),
                contentText,
                fingerprint,
                item.sourceUrl().strip()
            ));
        }

        resultRepository.saveAll(results);
        resultRepository.flush();
        run.complete(collected.size(), results.size(), duplicateCount);
        return CollectionResult.from(run, false);
    }

    private void validate(
        CollectedKeywordBlogResult item,
        int index,
        LocalDate startDate,
        LocalDate endDate
    ) {
        if (item == null) {
            throw validationError(index, "항목이 null입니다.");
        }
        requireText(item.keywordGroupKey(), GROUP_KEY_MAX_LENGTH, index, "키워드 그룹 키");
        requireText(item.externalId(), EXTERNAL_ID_MAX_LENGTH, index, "외부 데이터 식별자");
        requireText(item.matchedKeyword(), KEYWORD_MAX_LENGTH, index, "검색어");
        requireText(item.contentText(), CONTENT_MAX_LENGTH, index, "제목·요약");
        requireText(item.sourceUrl(), SOURCE_URL_MAX_LENGTH, index, "원문 URL");
        if (item.publishedOn() == null
            || item.publishedOn().isBefore(startDate)
            || item.publishedOn().isAfter(endDate)) {
            throw validationError(index, "작성일이 수집 기간을 벗어났습니다.");
        }
    }

    private void requireText(
        String value,
        int maxLength,
        int index,
        String label
    ) {
        if (value == null || value.isBlank()) {
            throw validationError(index, label + "은(는) 필수입니다.");
        }
        if (value.strip().length() > maxLength) {
            throw validationError(index, label + "이(가) 허용 길이를 초과했습니다.");
        }
    }

    private CollectionIngestionException validationError(int index, String reason) {
        return new CollectionIngestionException(
            "키워드 수집 결과 " + (index + 1) + "번째 항목이 유효하지 않습니다: " + reason
        );
    }
}
