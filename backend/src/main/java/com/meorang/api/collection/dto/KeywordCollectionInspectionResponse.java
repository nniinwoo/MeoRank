package com.meorang.api.collection.dto;

import com.meorang.api.collection.dto.CollectionInspectionResponse.RunSummary;
import com.meorang.api.collection.keyword.blog.KeywordBlogResult;
import com.meorang.api.collection.keyword.domain.KeywordAudience;
import com.meorang.api.collection.keyword.domain.KeywordPurpose;
import com.meorang.api.collection.keyword.domain.SearchKeywordGroup;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record KeywordCollectionInspectionResponse(
    int keywordGroupCount,
    long totalBlogResultCount,
    long totalTrendPointCount,
    RunSummary latestBlogRun,
    RunSummary latestTrendRun,
    List<KeywordGroupSummary> keywordGroups,
    List<KeywordBlogResultSummary> blogResults,
    List<SearchTrendSummary> trends
) {

    public record KeywordGroupSummary(
        String groupKey,
        String displayName,
        KeywordAudience audience,
        KeywordPurpose purpose,
        String styleSlug,
        boolean anchor,
        long blogResultCount,
        List<String> keywords
    ) {

        public static KeywordGroupSummary from(
            SearchKeywordGroup group,
            long blogResultCount,
            List<String> keywords
        ) {
            return new KeywordGroupSummary(
                group.getGroupKey(),
                group.getDisplayName(),
                group.getAudience(),
                group.getPurpose(),
                group.getHairStyle() == null ? null : group.getHairStyle().getSlug(),
                group.isAnchorGroup(),
                blogResultCount,
                keywords
            );
        }
    }

    public record KeywordBlogResultSummary(
        Long id,
        String groupKey,
        String groupName,
        KeywordAudience audience,
        KeywordPurpose purpose,
        String matchedKeyword,
        LocalDate publishedOn,
        String contentText,
        String sourceUrl
    ) {

        public static KeywordBlogResultSummary from(KeywordBlogResult result) {
            SearchKeywordGroup group = result.getKeywordGroup();
            return new KeywordBlogResultSummary(
                result.getId(),
                group.getGroupKey(),
                group.getDisplayName(),
                group.getAudience(),
                group.getPurpose(),
                result.getMatchedKeyword(),
                result.getPublishedOn(),
                result.getContentText(),
                result.getSourceUrl()
            );
        }
    }

    public record SearchTrendSummary(
        String groupKey,
        String groupName,
        KeywordAudience audience,
        KeywordPurpose purpose,
        LocalDate latestPeriod,
        BigDecimal latestRatio,
        BigDecimal currentMonthAverage,
        BigDecimal previousComparableAverage,
        BigDecimal growthRate
    ) {
    }
}
