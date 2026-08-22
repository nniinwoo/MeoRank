package com.meorang.api.collection.keyword.repository;

import com.meorang.api.collection.keyword.domain.KeywordPurpose;
import com.meorang.api.collection.keyword.domain.SearchKeywordGroup;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SearchKeywordGroupRepository
    extends JpaRepository<SearchKeywordGroup, Long> {

    @EntityGraph(attributePaths = "hairStyle")
    Optional<SearchKeywordGroup> findByGroupKey(String groupKey);

    @EntityGraph(attributePaths = "hairStyle")
    List<SearchKeywordGroup> findAllByEnabledTrueOrderByAudienceAscDisplayNameAsc();

    @EntityGraph(attributePaths = "hairStyle")
    List<SearchKeywordGroup> findByEnabledTrueAndPurposeOrderByDisplayNameAsc(
        KeywordPurpose purpose
    );

    Optional<SearchKeywordGroup> findFirstByEnabledTrueAndAnchorGroupTrue();
}
