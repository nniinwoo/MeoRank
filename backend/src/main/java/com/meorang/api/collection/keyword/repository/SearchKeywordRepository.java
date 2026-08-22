package com.meorang.api.collection.keyword.repository;

import com.meorang.api.collection.keyword.domain.SearchKeyword;
import com.meorang.api.collection.keyword.domain.SearchKeywordGroup;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SearchKeywordRepository extends JpaRepository<SearchKeyword, Long> {

    List<SearchKeyword> findByKeywordGroupAndEnabledTrueOrderByKeywordAsc(
        SearchKeywordGroup keywordGroup
    );

    boolean existsByKeywordGroupAndKeyword(SearchKeywordGroup keywordGroup, String keyword);
}
