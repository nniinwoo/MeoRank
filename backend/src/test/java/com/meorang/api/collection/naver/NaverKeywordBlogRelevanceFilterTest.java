package com.meorang.api.collection.naver;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class NaverKeywordBlogRelevanceFilterTest {

    @Test
    void rejectsToyBlocksFromTwoBlockGroup() {
        assertThat(NaverKeywordBlogRelevanceFilter.shouldKeep(
            "two-block",
            "아이와 함께하는 소프트 투블럭 KC인증 DIY 조립 블럭 공구놀이"
        )).isFalse();
    }

    @Test
    void keepsHairRelatedSoftTwoBlockContent() {
        assertThat(NaverKeywordBlogRelevanceFilter.shouldKeep(
            "two-block",
            "미용실에서 옆머리를 자연스럽게 정리한 소프트 투블럭 커트"
        )).isTrue();
    }

    @Test
    void doesNotApplyTwoBlockRuleToOtherGroups() {
        assertThat(NaverKeywordBlogRelevanceFilter.shouldKeep(
            "shadow-perm",
            "일반적인 검색 결과"
        )).isTrue();
    }
}