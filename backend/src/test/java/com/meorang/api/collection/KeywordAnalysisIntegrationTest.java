package com.meorang.api.collection;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.meorang.api.collection.keyword.domain.KeywordPurpose;
import com.meorang.api.collection.keyword.blog.KeywordBlogResultRepository;
import com.meorang.api.collection.keyword.repository.SearchKeywordGroupRepository;
import com.meorang.api.collection.naver.NaverBlogSearchClient;
import com.meorang.api.collection.naver.NaverBlogSearchResponse;
import com.meorang.api.collection.naver.NaverKeywordBlogCollectionService;
import com.meorang.api.collection.naver.NaverSearchTrendClient;
import com.meorang.api.collection.naver.NaverSearchTrendCollectionService;
import com.meorang.api.collection.naver.NaverSearchTrendRequest;
import com.meorang.api.collection.naver.NaverSearchTrendResponse;
import com.meorang.api.collection.service.CollectionResult;
import com.meorang.api.ranking.domain.RankingPeriod;
import com.meorang.api.ranking.repository.RankingSnapshotRepository;
import com.meorang.api.ranking.service.SearchTrendRankingGenerationService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
    "app.collection.naver-blog.client-id=test-client-id",
    "app.collection.naver-blog.client-secret=test-client-secret",
    "app.collection.naver-search-trend.client-id=test-client-id",
    "app.collection.naver-search-trend.client-secret=test-client-secret"
})
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class KeywordAnalysisIntegrationTest {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    @Autowired
    private NaverKeywordBlogCollectionService blogCollectionService;

    @Autowired
    private NaverSearchTrendCollectionService trendCollectionService;

    @Autowired
    private SearchKeywordGroupRepository groupRepository;

    @Autowired
    private KeywordBlogResultRepository blogResultRepository;

    @Autowired
    private SearchTrendRankingGenerationService rankingGenerationService;

    @Autowired
    private RankingSnapshotRepository rankingSnapshotRepository;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NaverBlogSearchClient blogSearchClient;

    @MockitoBean
    private NaverSearchTrendClient trendClient;

    @Test
    void collectsCatalogBlogResultsAndComparableTrendWithoutRepeatingRun()
        throws Exception {
        LocalDate endDate = LocalDate.now(SEOUL).minusDays(1);
        String postdate = endDate.format(DateTimeFormatter.BASIC_ISO_DATE);
        AtomicInteger blogCalls = new AtomicInteger();
        when(blogSearchClient.search(anyString(), anyInt(), anyInt())).thenAnswer(invocation -> {
            int call = blogCalls.incrementAndGet();
            String keyword = invocation.getArgument(0);
            List<NaverBlogSearchResponse.Item> items = keyword.contains("투블럭")
                ? List.of(
                    blogItem(
                        "https://blog.naver.com/example/" + call + "/hair",
                        "미용실에서 옆머리를 정리한 소프트 투블럭 커트",
                        postdate
                    ),
                    blogItem(
                        "https://blog.naver.com/example/" + call + "/toy",
                        "아이와 함께하는 KC인증 DIY 조립 블럭 공구놀이",
                        postdate
                    )
                )
                : List.of(blogItem(
                    "https://blog.naver.com/example/" + call,
                    "키워드별 제목과 요약",
                    postdate
                ));
            return new NaverBlogSearchResponse(
                items.size(),
                1,
                items.size(),
                items
            );
        });
        when(trendClient.search(any(NaverSearchTrendRequest.class)))
            .thenAnswer(invocation -> trendResponse(invocation.getArgument(0)));

        LocalDate blogStart = endDate.withDayOfMonth(1);
        LocalDate trendStart = blogStart.minusMonths(1);
        CollectionResult firstBlog = blogCollectionService.collect(blogStart, endDate);
        CollectionResult firstTrend = trendCollectionService.collect(trendStart, endDate);
        int firstBlogCallCount = blogCalls.get();
        CollectionResult reusedBlog = blogCollectionService.collect(blogStart, endDate);
        CollectionResult reusedTrend = trendCollectionService.collect(trendStart, endDate);

        assertThat(firstBlog.reused()).isFalse();
        assertThat(firstBlog.insertedCount()).isEqualTo(39);
        assertThat(firstBlog.duplicateCount()).isGreaterThan(0);
        assertThat(blogResultRepository.findAll())
            .noneMatch(result -> result.getContentText().contains("공구놀이"));
        assertThat(firstTrend.reused()).isFalse();
        assertThat(firstTrend.insertedCount()).isEqualTo(78);
        assertThat(reusedBlog.reused()).isTrue();
        assertThat(reusedTrend.reused()).isTrue();
        assertThat(blogCalls.get()).isEqualTo(firstBlogCallCount);
        assertThat(groupRepository.findByGroupKey("hair-cut").orElseThrow().getPurpose())
            .isEqualTo(KeywordPurpose.DISCOVERY);
        assertThat(groupRepository.findByGroupKey("gail-cut").orElseThrow().getPurpose())
            .isEqualTo(KeywordPurpose.STYLE);
        assertThat(groupRepository.findByGroupKey("cut-price").orElseThrow().getPurpose())
            .isEqualTo(KeywordPurpose.PRICE);

        rankingGenerationService.generate(trendStart);
        rankingGenerationService.generate(endDate);
        rankingGenerationService.generate(endDate);

        var currentRankings = rankingSnapshotRepository
            .findByPeriodAndSnapshotDateOrderByRankAsc(RankingPeriod.DAILY, endDate);
        assertThat(currentRankings).hasSize(5);
        assertThat(currentRankings.getFirst().getHairStyle().getSlug())
            .isEqualTo("shadow-perm");
        assertThat(currentRankings.getFirst().getRankChange()).isEqualTo(4);
        assertThat(currentRankings.getFirst().getScoringVersion()).isEqualTo("DAILY_V2");
        assertThat(currentRankings.getFirst().getTrendInterest()).isPositive();
        assertThat(rankingSnapshotRepository.findByPeriodAndScoringVersion(
            RankingPeriod.DAILY,
            "DEMO_SEED_V1"
        )).isEmpty();

        mockMvc.perform(get("/api/collections/naver-keywords").param("limit", "20"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.keywordGroupCount").value(39))
            .andExpect(jsonPath("$.totalBlogResultCount").value(39))
            .andExpect(jsonPath("$.totalTrendPointCount").value(78))
            .andExpect(jsonPath("$.latestBlogRun.status").value("COMPLETED"))
            .andExpect(jsonPath("$.latestTrendRun.status").value("COMPLETED"))
            .andExpect(jsonPath("$.keywordGroups", hasSize(39)))
            .andExpect(jsonPath("$.blogResults", hasSize(20)))
            .andExpect(jsonPath("$.trends", hasSize(39)))
            .andExpect(jsonPath("$.trends[0].latestRatio").value(greaterThan(0.0)));

        mockMvc.perform(get("/api/rankings").param("period", "daily"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.snapshotDate").value(endDate.toString()))
            .andExpect(jsonPath("$.scoringVersion").value("DAILY_V2"))
            .andExpect(jsonPath("$.rankings", hasSize(5)))
            .andExpect(jsonPath("$.rankings[0].slug").value("shadow-perm"))
            .andExpect(jsonPath("$.rankings[0].mentionCount").value((Object) null))
            .andExpect(jsonPath("$.rankings[0].positiveRatio").value((Object) null))
            .andExpect(jsonPath("$.rankings[0].trendInterest").value(greaterThan(0.0)));


        verify(blogSearchClient, never()).search(eq("투블럭"), anyInt(), anyInt());
        verify(trendClient, times(10)).search(any(NaverSearchTrendRequest.class));
    }

    private NaverBlogSearchResponse.Item blogItem(
        String link,
        String description,
        String postdate
    ) {
        return new NaverBlogSearchResponse.Item(
            "<b>검색 결과</b>",
            link,
            description,
            "작성자",
            "https://blog.naver.com/example",
            postdate
        );
    }

    private NaverSearchTrendResponse trendResponse(NaverSearchTrendRequest request) {
        LocalDate previousDate = request.startDate();
        LocalDate currentDate = request.endDate();
        List<NaverSearchTrendResponse.Result> results = request.keywordGroups().stream()
            .map(group -> {
                BigDecimal previousRatio = ratioFor(group.groupName(), true);
                BigDecimal currentRatio = ratioFor(group.groupName(), false);
                return new NaverSearchTrendResponse.Result(
                    group.groupName(),
                    group.keywords(),
                    List.of(
                        new NaverSearchTrendResponse.DataPoint(
                            previousDate,
                            previousRatio
                        ),
                        new NaverSearchTrendResponse.DataPoint(currentDate, currentRatio)
                    )
                );
            })
            .toList();
        return new NaverSearchTrendResponse(results);
    }

    private BigDecimal ratioFor(String groupKey, boolean previous) {
        if (groupKey.equals("hair-style")) {
            return BigDecimal.valueOf(50);
        }
        return switch (groupKey) {
            case "shadow-perm" -> BigDecimal.valueOf(previous ? 10 : 45);
            case "layered-cut" -> BigDecimal.valueOf(previous ? 20 : 35);
            case "build-perm" -> BigDecimal.valueOf(previous ? 30 : 25);
            case "comma-hair" -> BigDecimal.valueOf(previous ? 40 : 15);
            case "hush-cut" -> BigDecimal.valueOf(previous ? 45 : 5);
            default -> BigDecimal.valueOf(25);
        };
    }
}