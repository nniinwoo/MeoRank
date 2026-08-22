package com.meorang.api.collection.naver;

import com.meorang.api.collection.keyword.blog.CollectedKeywordBlogResult;
import com.meorang.api.collection.keyword.domain.SearchKeyword;
import com.meorang.api.collection.keyword.domain.SearchKeywordGroup;
import com.meorang.api.collection.keyword.repository.SearchKeywordGroupRepository;
import com.meorang.api.collection.keyword.repository.SearchKeywordRepository;
import com.meorang.api.common.error.BadRequestException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class NaverKeywordBlogCollector {

    private final NaverBlogSearchClient searchClient;
    private final NaverBlogProperties blogProperties;
    private final SearchKeywordGroupRepository groupRepository;
    private final SearchKeywordRepository keywordRepository;

    public NaverKeywordBlogCollector(
        NaverBlogSearchClient searchClient,
        NaverBlogProperties blogProperties,
        SearchKeywordGroupRepository groupRepository,
        SearchKeywordRepository keywordRepository
    ) {
        this.searchClient = searchClient;
        this.blogProperties = blogProperties;
        this.groupRepository = groupRepository;
        this.keywordRepository = keywordRepository;
    }

    public List<CollectedKeywordBlogResult> collect(
        LocalDate startDate,
        LocalDate endDate
    ) {
        blogProperties.validateForCollection();
        List<SearchKeywordGroup> groups = groupRepository
            .findAllByEnabledTrueOrderByAudienceAscDisplayNameAsc();
        if (groups.isEmpty()) {
            throw new BadRequestException("수집할 키워드가 없습니다.");
        }

        List<CollectedKeywordBlogResult> collected = new ArrayList<>();
        for (SearchKeywordGroup group : groups) {
            List<SearchKeyword> keywords = keywordRepository
                .findByKeywordGroupAndEnabledTrueOrderByKeywordAsc(group);
            if (keywords.isEmpty()) {
                throw new BadRequestException("검색어가 없는 키워드 그룹이 있습니다.");
            }
            for (SearchKeyword keyword : keywords) {
                collectKeyword(group, keyword.getKeyword(), startDate, endDate, collected);
            }
        }
        return collected;
    }

    private void collectKeyword(
        SearchKeywordGroup group,
        String keyword,
        LocalDate startDate,
        LocalDate endDate,
        List<CollectedKeywordBlogResult> collected
    ) {
        int display = blogProperties.display();
        for (int page = 0; page < blogProperties.maxPagesPerStyle(); page++) {
            int start = page * display + 1;
            NaverBlogSearchResponse response = searchClient.search(keyword, display, start);
            List<NaverBlogSearchResponse.Item> items = response.itemsOrEmpty();
            boolean reachedOlderPost = false;

            for (NaverBlogSearchResponse.Item item : items) {
                NaverBlogDocumentNormalizer.NormalizedDocument document =
                    NaverBlogDocumentNormalizer.normalize(item);
                if (document.publishedOn().isBefore(startDate)) {
                    reachedOlderPost = true;
                    continue;
                }
                if (document.publishedOn().isAfter(endDate)) {
                    continue;
                }
                if (!NaverKeywordBlogRelevanceFilter.shouldKeep(
                    group.getGroupKey(),
                    document.contentText()
                )) {
                    continue;
                }
                collected.add(new CollectedKeywordBlogResult(
                    group.getGroupKey(),
                    externalId(group.getGroupKey(), document.sourceUrl()),
                    keyword,
                    document.publishedOn(),
                    document.contentText(),
                    document.sourceUrl()
                ));
            }

            if (reachedOlderPost
                || items.size() < display
                || start + items.size() > response.total()) {
                break;
            }
        }
    }

    private String externalId(String groupKey, String sourceUrl) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                .digest((groupKey + "|" + sourceUrl).getBytes(StandardCharsets.UTF_8));
            return "naver-keyword-blog:" + HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 해시를 사용할 수 없습니다.");
        }
    }
}
