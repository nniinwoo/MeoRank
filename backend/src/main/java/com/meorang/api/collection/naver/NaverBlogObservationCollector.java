package com.meorang.api.collection.naver;

import com.meorang.api.collection.collector.CollectedObservation;
import com.meorang.api.collection.collector.CollectionRequest;
import com.meorang.api.collection.collector.ObservationCollector;
import com.meorang.api.collection.domain.ObservationSentiment;
import com.meorang.api.common.error.BadRequestException;
import com.meorang.api.style.domain.HairStyle;
import com.meorang.api.style.repository.HairStyleRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

@Component
public class NaverBlogObservationCollector implements ObservationCollector {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");
    private static final DateTimeFormatter POST_DATE_FORMAT = DateTimeFormatter.BASIC_ISO_DATE;
    private static final Pattern HTML_TAG = Pattern.compile("<[^>]+>");
    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    private final NaverBlogSearchClient searchClient;
    private final HairStyleRepository hairStyleRepository;
    private final NaverBlogProperties properties;

    public NaverBlogObservationCollector(
        NaverBlogSearchClient searchClient,
        HairStyleRepository hairStyleRepository,
        NaverBlogProperties properties
    ) {
        this.searchClient = searchClient;
        this.hairStyleRepository = hairStyleRepository;
        this.properties = properties;
    }

    @Override
    public List<CollectedObservation> collect(CollectionRequest request) {
        properties.validateForCollection();

        List<HairStyle> styles = hairStyleRepository.findAllByOrderByNameAsc();
        if (styles.isEmpty()) {
            throw new BadRequestException("수집할 헤어스타일이 없습니다.");
        }

        List<CollectedObservation> observations = new ArrayList<>();
        for (HairStyle style : styles) {
            collectStyle(style, request, observations);
        }
        return observations;
    }

    private void collectStyle(
        HairStyle style,
        CollectionRequest request,
        List<CollectedObservation> observations
    ) {
        int display = properties.display();
        for (int page = 0; page < properties.maxPagesPerStyle(); page++) {
            int start = page * display + 1;
            NaverBlogSearchResponse response = searchClient.search(style.getName(), display, start);
            List<NaverBlogSearchResponse.Item> items = response.itemsOrEmpty();
            boolean reachedOlderPost = false;

            for (NaverBlogSearchResponse.Item item : items) {
                if (item == null) {
                    throw new BadRequestException(
                        "네이버 블로그 API가 비어 있는 검색 항목을 반환했습니다."
                    );
                }

                OffsetDateTime observedAt = parseObservedAt(item.postdate());
                if (observedAt.isBefore(request.windowStart())) {
                    reachedOlderPost = true;
                    continue;
                }
                if (!observedAt.isBefore(request.windowEnd())) {
                    continue;
                }

                String sourceUrl = requireText(item.link(), "블로그 문서 링크");
                String contentText = cleanContent(item.title(), item.description());
                observations.add(new CollectedObservation(
                    externalId(style.getSlug(), sourceUrl),
                    style.getSlug(),
                    observedAt,
                    contentText,
                    0,
                    ObservationSentiment.UNKNOWN,
                    sourceUrl
                ));
            }

            if (reachedOlderPost
                || items.size() < display
                || start + items.size() > response.total()) {
                break;
            }
        }
    }

    private OffsetDateTime parseObservedAt(String postdate) {
        String value = requireText(postdate, "블로그 작성일");
        try {
            LocalDate date = LocalDate.parse(value, POST_DATE_FORMAT);
            return date.atStartOfDay(SEOUL).toOffsetDateTime();
        } catch (DateTimeParseException exception) {
            throw new BadRequestException(
                "네이버 블로그 API가 올바르지 않은 작성일을 반환했습니다."
            );
        }
    }

    private String cleanContent(String title, String description) {
        String combined = (cleanHtml(title) + " " + cleanHtml(description)).strip();
        if (combined.isBlank()) {
            throw new BadRequestException(
                "네이버 블로그 API가 내용이 없는 문서를 반환했습니다."
            );
        }
        return combined;
    }

    private String cleanHtml(String value) {
        if (value == null) {
            return "";
        }
        String withoutTags = HTML_TAG.matcher(value).replaceAll(" ");
        String decoded = HtmlUtils.htmlUnescape(withoutTags);
        return WHITESPACE.matcher(decoded).replaceAll(" ").strip();
    }

    private String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException(
                "네이버 블로그 API가 " + fieldName + "를 반환하지 않았습니다."
            );
        }
        return value.strip();
    }

    private String externalId(String styleSlug, String sourceUrl) {
        try {
            String identity = styleSlug + "|" + sourceUrl;
            byte[] digest = MessageDigest.getInstance("SHA-256")
                .digest(identity.getBytes(StandardCharsets.UTF_8));
            return "naver-blog:" + HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 해시를 사용할 수 없습니다.");
        }
    }
}
