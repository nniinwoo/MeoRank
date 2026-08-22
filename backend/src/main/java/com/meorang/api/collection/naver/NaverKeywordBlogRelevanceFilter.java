package com.meorang.api.collection.naver;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

final class NaverKeywordBlogRelevanceFilter {

    private static final String TWO_BLOCK_GROUP_KEY = "two-block";
    private static final List<String> TOY_MARKERS = List.of(
        "장난감",
        "블럭놀이",
        "블록놀이",
        "조립 블럭",
        "조립블럭",
        "조립 블록",
        "조립블록",
        "공구놀이",
        "kc인증",
        "부모님과 함께",
        "아이와 함께"
    );
    private static final List<String> HAIR_MARKERS = List.of(
        "미용실",
        "헤어",
        "머리",
        "커트",
        "컷",
        "펌",
        "상고",
        "바버",
        "디자이너",
        "두피",
        "모발",
        "앞머리",
        "옆머리",
        "뒷머리",
        "가르마",
        "살롱"
    );

    private NaverKeywordBlogRelevanceFilter() {
    }

    static boolean shouldKeep(String groupKey, String contentText) {
        if (!TWO_BLOCK_GROUP_KEY.equals(groupKey)) {
            return true;
        }
        if (contentText == null || contentText.isBlank()) {
            return false;
        }

        String normalized = Normalizer.normalize(contentText, Normalizer.Form.NFKC)
            .toLowerCase(Locale.ROOT)
            .replaceAll("\\s+", " ")
            .trim();
        if (TOY_MARKERS.stream().anyMatch(normalized::contains)) {
            return false;
        }
        return HAIR_MARKERS.stream().anyMatch(normalized::contains);
    }
}