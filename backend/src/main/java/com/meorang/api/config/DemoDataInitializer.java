package com.meorang.api.config;

import com.meorang.api.ranking.domain.RankingPeriod;
import com.meorang.api.ranking.domain.RankingSnapshot;
import com.meorang.api.ranking.repository.RankingSnapshotRepository;
import com.meorang.api.style.domain.HairStyle;
import com.meorang.api.style.repository.HairStyleRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(0)
@ConditionalOnProperty(name = "app.seed-demo-data", havingValue = "true")
public class DemoDataInitializer implements ApplicationRunner {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final HairStyleRepository hairStyleRepository;
    private final RankingSnapshotRepository rankingSnapshotRepository;

    public DemoDataInitializer(
        HairStyleRepository hairStyleRepository,
        RankingSnapshotRepository rankingSnapshotRepository
    ) {
        this.hairStyleRepository = hairStyleRepository;
        this.rankingSnapshotRepository = rankingSnapshotRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (hairStyleRepository.count() > 0) {
            return;
        }

        List<HairStyle> styles = hairStyleRepository.saveAll(List.of(
            new HairStyle(
                "shadow-perm", "쉐도우펌", "펌", "숏",
                "부드러운 그림자처럼 자연스러운 볼륨이 이어지는 남성 펌",
                "보통", "plum", List.of("볼륨", "자연스러움")
            ),
            new HairStyle(
                "layered-cut", "레이어드컷", "커트", "롱",
                "층을 내어 가볍고 풍성한 움직임을 만드는 대표적인 롱 헤어",
                "쉬움", "coral", List.of("가벼움", "얼굴선")
            ),
            new HairStyle(
                "build-perm", "빌드펌", "펌", "미디엄",
                "C컬과 S컬을 조합해 자연스럽게 쌓아 올린 볼륨 펌",
                "보통", "sage", List.of("여신머리", "볼륨")
            ),
            new HairStyle(
                "comma-hair", "콤마헤어", "스타일링", "숏",
                "앞머리를 쉼표처럼 부드럽게 말아 이마를 살짝 드러내는 스타일",
                "어려움", "blue", List.of("앞머리", "깔끔함")
            ),
            new HairStyle(
                "hush-cut", "허쉬컷", "커트", "미디엄",
                "가볍게 흩어지는 층과 질감이 매력적인 중간 길이 커트",
                "쉬움", "sand", List.of("질감", "가벼움")
            )
        ));

        LocalDate today = LocalDate.now(SEOUL);
        List<RankingSnapshot> snapshots = new ArrayList<>();
        snapshots.addAll(createPeriod(styles, RankingPeriod.DAILY, today,
            List.of("92.80", "89.40", "86.10", "81.70", "78.90")));
        snapshots.addAll(createPeriod(styles, RankingPeriod.WEEKLY, today,
            List.of("91.20", "87.80", "84.50", "80.10", "77.30")));
        snapshots.addAll(createPeriod(styles, RankingPeriod.MONTHLY, today,
            List.of("89.60", "86.20", "82.90", "78.50", "75.70")));
        rankingSnapshotRepository.saveAll(snapshots);
    }

    private List<RankingSnapshot> createPeriod(
        List<HairStyle> styles,
        RankingPeriod period,
        LocalDate date,
        List<String> scores
    ) {
        int[] changes = {2, -1, 1, 0, 3};
        int[] mentions = {1284, 1132, 948, 731, 654};
        String[] ratios = {"0.8700", "0.9100", "0.8400", "0.7900", "0.8200"};

        OffsetDateTime generatedAt = OffsetDateTime.now(SEOUL);
        List<RankingSnapshot> results = new ArrayList<>();
        for (int index = 0; index < styles.size(); index++) {
            results.add(new RankingSnapshot(
                styles.get(index),
                period,
                date,
                index + 1,
                new BigDecimal(scores.get(index)),
                changes[index],
                mentions[index],
                new BigDecimal(ratios[index]),
                "DEMO_SEED_V1",
                generatedAt
            ));
        }
        return results;
    }
}

