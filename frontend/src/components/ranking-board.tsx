"use client";

import Image from "next/image";
import Link from "next/link";
import { TrendCookieScale } from "@/components/cookie-rating";
import { useEffect, useMemo, useState } from "react";
import { fetchRankings } from "@/lib/api";
import { createDemoResponse } from "@/lib/mock-data";
import { getStyleImage } from "@/lib/style-images";
import type { HairRanking, RankingPeriod, RankingResponse } from "@/lib/types";

const periods: Array<{ id: RankingPeriod; label: string; caption: string }> = [
  { id: "daily", label: "일간", caption: "어제 하루" },
  { id: "weekly", label: "주간", caption: "최근 7일" },
  { id: "monthly", label: "월간", caption: "최근 30일" },
];

function Movement({ change }: { change: number }) {
  if (change === 0) return <span className="movement movement-stay">–</span>;
  return (
    <span className={`movement ${change > 0 ? "movement-up" : "movement-down"}`}>
      {change > 0 ? "▲" : "▼"} {Math.abs(change)}
    </span>
  );
}

function metricSummary(item: HairRanking, scoringVersion: string) {
  if (scoringVersion === "DAILY_V2") {
    const interest = item.trendInterest === null
      ? "관심도 없음"
      : `검색 관심도 ${item.trendInterest.toFixed(1)}`;
    const growth = item.trendGrowthRate === null
      ? "전월 비교 없음"
      : `전월 동기 대비 ${item.trendGrowthRate > 0 ? "+" : ""}${item.trendGrowthRate.toFixed(1)}%`;
    return `${interest} · ${growth} · 블로그·감정 미반영`;
  }
  if (item.positiveRatio === null || item.mentionCount === null) {
    return "저장된 랭킹 지표";
  }
  return `저장 지표 · 긍정 ${Math.round(item.positiveRatio * 100)}% · 언급 ${item.mentionCount.toLocaleString()}건`;
}

function HairVisual({ item }: { item: HairRanking }) {
  return (
    <div className={`hair-visual tone-${item.tone}`}>
      <Image
        className="hair-photo"
        src={getStyleImage(item.slug)}
        alt={`${item.name} 헤어스타일 예시`}
        fill
        sizes="(max-width: 700px) 76px, 105px"
      />
      <span className="ai-image-badge">AI</span>
    </div>
  );
}

function TrendSpotlight({ item }: { item: HairRanking }) {
  const growth = item.trendGrowthRate === null
    ? "비교 데이터 없음"
    : (item.trendGrowthRate > 0 ? "+" : "") + item.trendGrowthRate.toFixed(1) + "%";
  const image = item.slug === "layered-cut"
    ? "/images/trends/layered-cut-spotlight-v1.png"
    : getStyleImage(item.slug);

  return (
    <article className="trend-spotlight" aria-labelledby="trend-spotlight-title">
      <div className="trend-spotlight-media">
        <Image
          src={image}
          alt={`${item.name} AI 생성 참고 이미지`}
          fill
          sizes="(max-width: 700px) 100vw, 46vw"
          priority
        />
        <span>AI 생성 참고 이미지</span>
      </div>
      <div className="trend-spotlight-copy">
        <span className="section-kicker">COLLECTED TREND · CURRENT NO.1</span>
        <h3 id="trend-spotlight-title">검색 관심도 1위, {item.name}</h3>
        <p>{item.description}</p>
        <dl>
          <div><dt>트렌드 점수</dt><dd>{item.score.toFixed(1)}</dd></div>
          <div><dt>이번 달 관심도</dt><dd>{item.trendInterest?.toFixed(1) ?? "-"}</dd></div>
          <div><dt>전월 동기 대비</dt><dd>{growth}</dd></div>
        </dl>
        <small>
          관심도는 실제 검색 횟수가 아닌 네이버 데이터랩 상대 지수입니다.
          이미지는 스타일 이해를 돕는 AI 참고 자료이며 실제 시술 결과와 다를 수 있습니다.
        </small>
        <Link href={`/styles/${encodeURIComponent(item.slug)}`}>스타일 자세히 보기 →</Link>
      </div>
    </article>
  );
}

function RankingRow({
  item,
  scoringVersion,
}: {
  item: HairRanking;
  scoringVersion: string;
}) {
  return (
    <article className={`ranking-row ranking-${item.rank}`}>
      <div className="rank-number">
        <strong>{String(item.rank).padStart(2, "0")}</strong>
        <Movement change={item.rankChange} />
      </div>
      <HairVisual item={item} />
      <div className="ranking-summary">
        <div className="tags">
          {item.tags.map((tag) => <span key={tag}>{tag}</span>)}
        </div>
        <h3>{item.name}</h3>
        <p>{item.description}</p>
      </div>
      <div className="ranking-metrics">
        <div><span>트렌드 점수</span><strong>{item.score.toFixed(1)}</strong></div>
        <TrendCookieScale score={item.score} />
        <div className="meter"><i style={{ width: `${item.score}%` }} /></div>
        <small>{metricSummary(item, scoringVersion)}</small>
      </div>
      <Link className="round-link" href={`/styles/${encodeURIComponent(item.slug)}`} aria-label={`${item.name} 자세히 보기`}>↗</Link>
    </article>
  );
}

export function RankingBoard() {
  const [period, setPeriod] = useState<RankingPeriod>("daily");
  const [data, setData] = useState<RankingResponse>(() => createDemoResponse("daily"));
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let active = true;
    fetchRankings(period).then((nextData) => {
      if (active) {
        setData(nextData);
        setLoading(false);
      }
    });
    return () => { active = false; };
  }, [period]);

  const dateLabel = useMemo(() => {
    return new Intl.DateTimeFormat("ko-KR", { month: "long", day: "numeric" }).format(
      new Date(`${data.snapshotDate}T00:00:00`),
    );
  }, [data.snapshotDate]);

  return (
    <section className="section ranking-section" id="ranking">
      <div className="section-heading">
        <div>
          <span className="section-kicker">TREND RANKING</span>
          <h2>{data.scoringVersion === "DAILY_V2" ? "검색 관심도로 본 지금의 머리" : "기간별로 살펴보는 머리"}</h2>
        </div>
        <p>{dateLabel} 기준 · 저장된 스냅샷</p>
      </div>

      <div className="period-tabs" role="tablist" aria-label="랭킹 기간">
        {periods.map((item) => (
          <button
            key={item.id}
            role="tab"
            aria-selected={period === item.id}
            className={period === item.id ? "active" : ""}
            onClick={() => {
              setLoading(true);
              setPeriod(item.id);
            }}
          >
            <strong>{item.label}</strong><span>{item.caption}</span>
          </button>
        ))}
      </div>

      {data.scoringVersion === "DAILY_V2" && data.rankings[0] ? (
        <TrendSpotlight item={data.rankings[0]} />
      ) : null}

      <div className={`ranking-list ${loading ? "is-loading" : ""}`} aria-live="polite">
        {data.rankings.map((item) => (
          <RankingRow
            key={item.slug}
            item={item}
            scoringVersion={data.scoringVersion}
          />
        ))}
      </div>

      <div className="ranking-footnote">
        <span className={data.isDemo ? "demo-dot" : "api-dot"} />
        {data.isDemo
          ? "백엔드 연결 실패로 프런트엔드 데모 데이터를 표시합니다."
          : data.scoringVersion === "DAILY_V2"
            ? "네이버 검색 관심도로 생성한 DAILY_V2 스냅샷입니다. 블로그 글 수와 감정은 점수에 넣지 않습니다."
            : "백엔드의 저장된 스냅샷입니다. 로컬 환경에서는 데모 시드일 수 있습니다."}
        <a href="#method">산정 방식 보기 →</a>
      </div>
    </section>
  );
}
