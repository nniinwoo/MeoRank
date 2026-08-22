package com.meorang.api.collection.naver;

import com.meorang.api.common.error.BadRequestException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;
import org.springframework.web.util.HtmlUtils;

public final class NaverBlogDocumentNormalizer {

    private static final DateTimeFormatter POST_DATE_FORMAT =
        DateTimeFormatter.BASIC_ISO_DATE;
    private static final Pattern HTML_TAG = Pattern.compile("<[^>]+>");
    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    private NaverBlogDocumentNormalizer() {
    }

    public static NormalizedDocument normalize(NaverBlogSearchResponse.Item item) {
        if (item == null) {
            throw new BadRequestException(
                "네이버 블로그 API가 비어 있는 검색 항목을 반환했습니다."
            );
        }
        String sourceUrl = requireText(item.link(), "블로그 문서 링크");
        String contentText = cleanContent(item.title(), item.description());
        return new NormalizedDocument(parseDate(item.postdate()), contentText, sourceUrl);
    }

    private static LocalDate parseDate(String postdate) {
        String value = requireText(postdate, "블로그 작성일");
        try {
            return LocalDate.parse(value, POST_DATE_FORMAT);
        } catch (DateTimeParseException exception) {
            throw new BadRequestException(
                "네이버 블로그 API가 올바르지 않은 작성일을 반환했습니다."
            );
        }
    }

    private static String cleanContent(String title, String description) {
        String combined = (cleanHtml(title) + " " + cleanHtml(description)).strip();
        if (combined.isBlank()) {
            throw new BadRequestException(
                "네이버 블로그 API가 내용이 없는 문서를 반환했습니다."
            );
        }
        return combined;
    }

    private static String cleanHtml(String value) {
        if (value == null) {
            return "";
        }
        String withoutTags = HTML_TAG.matcher(value).replaceAll(" ");
        String decoded = HtmlUtils.htmlUnescape(withoutTags);
        return WHITESPACE.matcher(decoded).replaceAll(" ").strip();
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException(
                "네이버 블로그 API가 " + fieldName + "를 반환하지 않았습니다."
            );
        }
        return value.strip();
    }

    public record NormalizedDocument(
        LocalDate publishedOn,
        String contentText,
        String sourceUrl
    ) {
    }
}
