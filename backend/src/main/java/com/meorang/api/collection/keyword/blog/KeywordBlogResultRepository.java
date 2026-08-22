package com.meorang.api.collection.keyword.blog;

import com.meorang.api.collection.keyword.domain.SearchKeywordGroup;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KeywordBlogResultRepository
    extends JpaRepository<KeywordBlogResult, Long> {

    boolean existsByKeywordGroupAndExternalId(
        SearchKeywordGroup keywordGroup,
        String externalId
    );

    boolean existsByKeywordGroupAndContentFingerprint(
        SearchKeywordGroup keywordGroup,
        String contentFingerprint
    );

    long countByKeywordGroup(SearchKeywordGroup keywordGroup);

    @EntityGraph(attributePaths = {"keywordGroup", "keywordGroup.hairStyle"})
    List<KeywordBlogResult> findAllByOrderByPublishedOnDescIdDesc(Pageable pageable);
}
