package com.meorang.api.collection.keyword.blog;

import java.time.LocalDate;

public record CollectedKeywordBlogResult(
    String keywordGroupKey,
    String externalId,
    String matchedKeyword,
    LocalDate publishedOn,
    String contentText,
    String sourceUrl
) {
}
