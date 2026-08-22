package com.meorang.api.collection.keyword;

import com.meorang.api.collection.keyword.domain.KeywordAudience;
import com.meorang.api.collection.keyword.domain.KeywordPurpose;
import com.meorang.api.collection.keyword.domain.SearchKeyword;
import com.meorang.api.collection.keyword.domain.SearchKeywordGroup;
import com.meorang.api.collection.keyword.repository.SearchKeywordGroupRepository;
import com.meorang.api.collection.keyword.repository.SearchKeywordRepository;
import com.meorang.api.style.domain.HairStyle;
import com.meorang.api.style.repository.HairStyleRepository;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(10)
public class KeywordCatalogInitializer implements ApplicationRunner {

    private final SearchKeywordGroupRepository groupRepository;
    private final SearchKeywordRepository keywordRepository;
    private final HairStyleRepository hairStyleRepository;

    public KeywordCatalogInitializer(
        SearchKeywordGroupRepository groupRepository,
        SearchKeywordRepository keywordRepository,
        HairStyleRepository hairStyleRepository
    ) {
        this.groupRepository = groupRepository;
        this.keywordRepository = keywordRepository;
        this.hairStyleRepository = hairStyleRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        for (Definition definition : definitions()) {
            HairStyle hairStyle = definition.styleSlug() == null
                ? null
                : hairStyleRepository.findBySlug(definition.styleSlug()).orElse(null);
            SearchKeywordGroup group = groupRepository.findByGroupKey(definition.groupKey())
                .orElseGet(() -> groupRepository.save(new SearchKeywordGroup(
                    definition.groupKey(),
                    definition.displayName(),
                    definition.audience(),
                    definition.purpose(),
                    hairStyle,
                    definition.anchor()
                )));
            group.applyCatalogDefinition(
                definition.displayName(),
                definition.audience(),
                definition.purpose(),
                hairStyle,
                definition.anchor()
            );

            List<SearchKeyword> existingKeywords = keywordRepository
                .findByKeywordGroupAndEnabledTrueOrderByKeywordAsc(group);
            keywordRepository.deleteAll(existingKeywords.stream()
                .filter(keyword -> !definition.terms().contains(keyword.getKeyword()))
                .toList());

            for (String term : definition.terms()) {
                if (!keywordRepository.existsByKeywordGroupAndKeyword(group, term)) {
                    keywordRepository.save(new SearchKeyword(group, term));
                }
            }
        }
    }

    private List<Definition> definitions() {
        return List.of(
            common("hair-style", "헤어스타일", true, "헤어스타일", "머리스타일"),
            common("hair-cut", "헤어컷", false, "헤어컷", "헤어 컷", "머리 자르기"),
            common("salon-cut", "미용실 커트", false, "미용실 커트", "미용실 컷"),
            common("perm", "펌·파마", false, "펌", "파마"),
            common("hair-dye", "염색", false, "염색", "헤어 염색"),
            common("bleach", "탈색", false, "탈색", "헤어 탈색"),
            common("magic-straight", "매직", false,
                "헤어 매직", "미용실 매직", "볼륨매직"),
            common("hair-recommendation", "머리 추천", false, "머리 추천", "헤어스타일 추천"),
            common("salon-recommendation", "미용실 추천", false, "미용실 추천"),
            price("cut-price", "커트 비용", "커트 비용", "커트 가격", "미용실 커트 가격"),
            price("perm-price", "펌 비용", "펌 비용", "펌 가격", "파마 가격"),
            price("dye-price", "염색 비용", "염색 비용", "염색 가격"),
            audience("male-style", "남자 헤어스타일", KeywordAudience.MALE,
                "남자 헤어스타일", "남자 머리"),
            audience("male-cut", "남자 커트", KeywordAudience.MALE,
                "남자 커트", "남자 헤어컷"),
            audience("male-perm", "남자 펌", KeywordAudience.MALE,
                "남자 펌", "남자 파마"),
            audience("male-dye", "남자 염색", KeywordAudience.MALE, "남자 염색"),
            audience("male-short", "남자 짧은 머리", KeywordAudience.MALE,
                "남자 짧은 머리", "남자 숏헤어"),
            candidateStyle("gail-cut", "가일컷", KeywordAudience.MALE, "가일컷", "가일 컷"),
            candidateStyle("leaf-cut", "리프컷", KeywordAudience.MALE, "리프컷", "리프 컷"),
            candidateStyle("down-perm", "다운펌", KeywordAudience.MALE, "다운펌", "다운 펌"),
            candidateStyle("ivy-league-cut", "아이비리그컷", KeywordAudience.MALE,
                "아이비리그컷", "아이비리그 컷"),
            candidateStyle("two-block", "투블럭", KeywordAudience.MALE,
                "남자 투블럭", "투블럭 헤어", "투블럭 커트"),
            audience("female-style", "여자 헤어스타일", KeywordAudience.FEMALE,
                "여자 헤어스타일", "여자 머리"),
            audience("female-cut", "여자 커트", KeywordAudience.FEMALE,
                "여자 커트", "여자 헤어컷"),
            audience("female-perm", "여자 펌", KeywordAudience.FEMALE,
                "여자 펌", "여자 파마"),
            audience("female-dye", "여자 염색", KeywordAudience.FEMALE, "여자 염색"),
            audience("short-cut", "여자 숏컷", KeywordAudience.FEMALE,
                "여자 숏컷", "여자 짧은 머리"),
            audience("bob", "단발", KeywordAudience.FEMALE, "단발", "여자 단발"),
            audience("medium-hair", "중단발", KeywordAudience.FEMALE,
                "중단발", "여자 중단발"),
            audience("long-hair", "긴머리", KeywordAudience.FEMALE,
                "긴머리", "여자 긴머리"),
            candidateStyle("tassel-cut", "태슬컷", KeywordAudience.FEMALE, "태슬컷", "태슬 컷"),
            candidateStyle("hippie-perm", "히피펌", KeywordAudience.FEMALE, "히피펌", "히피 펌"),
            candidateStyle("c-curl-perm", "C컬펌", KeywordAudience.FEMALE,
                "C컬펌", "C컬 펌", "씨컬펌"),
            candidateStyle("s-curl-perm", "S컬펌", KeywordAudience.FEMALE,
                "S컬펌", "S컬 펌", "에스컬펌"),
            style("shadow-perm", "쉐도우펌", "shadow-perm", KeywordAudience.MALE,
                "쉐도우펌", "쉐도우 펌", "남자 쉐도우펌"),
            style("layered-cut", "레이어드컷", "layered-cut", KeywordAudience.FEMALE,
                "레이어드컷", "레이어드 컷", "여자 레이어드컷", "중단발 레이어드컷"),
            style("build-perm", "빌드펌", "build-perm", KeywordAudience.FEMALE,
                "빌드펌", "빌드 펌", "여자 빌드펌"),
            style("comma-hair", "콤마헤어", "comma-hair", KeywordAudience.MALE,
                "콤마헤어", "콤마 머리", "남자 콤마헤어"),
            style("hush-cut", "허쉬컷", "hush-cut", KeywordAudience.FEMALE,
                "허쉬컷", "허쉬 컷", "여자 허쉬컷")
        );
    }

    private Definition common(
        String key,
        String name,
        boolean anchor,
        String... terms
    ) {
        return new Definition(
            key, name, KeywordAudience.COMMON, KeywordPurpose.DISCOVERY,
            null, anchor, List.of(terms)
        );
    }

    private Definition price(String key, String name, String... terms) {
        return new Definition(
            key, name, KeywordAudience.COMMON, KeywordPurpose.PRICE,
            null, false, List.of(terms)
        );
    }

    private Definition audience(
        String key,
        String name,
        KeywordAudience audience,
        String... terms
    ) {
        return new Definition(
            key, name, audience, KeywordPurpose.DISCOVERY,
            null, false, List.of(terms)
        );
    }

    private Definition candidateStyle(
        String key,
        String name,
        KeywordAudience audience,
        String... terms
    ) {
        return new Definition(
            key, name, audience, KeywordPurpose.STYLE,
            null, false, List.of(terms)
        );
    }

    private Definition style(
        String key,
        String name,
        String styleSlug,
        KeywordAudience audience,
        String... terms
    ) {
        return new Definition(
            key, name, audience, KeywordPurpose.STYLE,
            styleSlug, false, List.of(terms)
        );
    }

    private record Definition(
        String groupKey,
        String displayName,
        KeywordAudience audience,
        KeywordPurpose purpose,
        String styleSlug,
        boolean anchor,
        List<String> terms
    ) {
    }
}
