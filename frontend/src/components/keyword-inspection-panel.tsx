"use client";

import Link from "next/link";
import { useMemo, useState } from "react";
import type {
  KeywordAudience,
  KeywordCollectionInspectionResponse,
  KeywordPurpose,
} from "@/lib/keyword-types";
import type { CollectionRunSummary } from "@/lib/types";

const audienceLabel: Record<KeywordAudience, string> = {
  COMMON: "공통",
  MALE: "남성 중심",
  FEMALE: "여성 중심",
};

const purposeLabel: Record<KeywordPurpose, string> = {
  DISCOVERY: "발견용",
  STYLE: "스타일용",
  PRICE: "가격용",
};

const runStatusLabel: Record<CollectionRunSummary["status"], string> = {
  RUNNING: "수집 중",
  COMPLETED: "수집 완료",
  FAILED: "수집 실패",
};

const runDateFormatter = new Intl.DateTimeFormat("ko-KR", {
  dateStyle: "medium",
  timeStyle: "short",
  timeZone: "Asia/Seoul",
});

function ratioText(value: number | null) {
  return value === null ? "데이터 없음" : value.toFixed(2);
}

function growthText(value: number | null) {
  if (value === null) {
    return "비교 불가";
  }
  return (value > 0 ? "+" : "") + value.toFixed(1) + "%";
}

function runDateText(value: string | null) {
  return value ? runDateFormatter.format(new Date(value)) : "진행 중";
}

function KeywordRunCard({
  kind,
  title,
  run,
}: {
  kind: "blog" | "trend";
  title: string;
  run: CollectionRunSummary | null;
}) {
  const headingId = kind + "-run-title";

  if (!run) {
    return (
      <article className="keyword-run-card keyword-run-empty" aria-labelledby={headingId}>
        <span className="section-kicker">{kind === "blog" ? "BLOG RUN" : "TREND RUN"}</span>
        <h2 id={headingId}>{title}</h2>
        <p>아직 이 수집의 실행 기록이 없습니다.</p>
      </article>
    );
  }

  return (
    <article className="keyword-run-card" aria-labelledby={headingId}>
      <header>
        <div>
          <span className="section-kicker">{kind === "blog" ? "BLOG RUN" : "TREND RUN"}</span>
          <h2 id={headingId}>{title}</h2>
        </div>
        <span className={"collection-status status-" + run.status.toLowerCase()}>
          {runStatusLabel[run.status]}
        </span>
      </header>
      <dl>
        <div><dt>처리 대상</dt><dd>{run.fetchedCount.toLocaleString("ko-KR")}</dd></div>
        <div><dt>새로 저장</dt><dd>{run.insertedCount.toLocaleString("ko-KR")}</dd></div>
        <div><dt>중복 제외</dt><dd>{run.duplicateCount.toLocaleString("ko-KR")}</dd></div>
      </dl>
      <p>
        완료 {runDateText(run.finishedAt)}
        <span aria-hidden="true"> · </span>
        <code>{run.runKey}</code>
      </p>
    </article>
  );
}

export function KeywordInspectionPanel({
  data,
}: {
  data: KeywordCollectionInspectionResponse;
}) {
  const [audience, setAudience] = useState<KeywordAudience | "ALL">("ALL");
  const [purpose, setPurpose] = useState<KeywordPurpose | "ALL">("ALL");

  const filteredGroups = useMemo(
    () => data.keywordGroups.filter((group) =>
      (audience === "ALL" || group.audience === audience)
      && (purpose === "ALL" || group.purpose === purpose)),
    [audience, data.keywordGroups, purpose],
  );
  const visibleKeys = new Set(filteredGroups.map((group) => group.groupKey));
  const trendsByKey = new Map(data.trends.map((trend) => [trend.groupKey, trend]));
  const filteredResults = data.blogResults.filter((result) =>
    visibleKeys.has(result.groupKey));

  return (
    <section className="keyword-inspection" aria-labelledby="keyword-overview-title">
      <div className="keyword-overview-hero">
        <div>
          <span className="section-kicker">ACTIVE TREND COLLECTION</span>
          <h1 id="keyword-overview-title">
            랭킹에 쓰는 데이터를<br /><em>바로 확인해요.</em>
          </h1>
          <p>
            아래 검색 관심도는 일간 DAILY_V2 랭킹의 근거입니다.
            블로그 결과는 새 스타일 발견과 오염 검수에만 사용하며 점수에는 넣지 않습니다.
          </p>
          <div className="collection-actions">
            <Link href="/">현재 랭킹 보기</Link>
            <a href="http://localhost:8080/h2-console" target="_blank" rel="noreferrer">
              H2 관리 화면 <span aria-hidden="true">↗</span>
            </a>
          </div>
        </div>
        <dl className="keyword-overview-metrics" aria-label="현재 키워드 수집 데이터">
          <div><dt>키워드 그룹</dt><dd>{data.keywordGroupCount.toLocaleString("ko-KR")}</dd></div>
          <div><dt>블로그 결과</dt><dd>{data.totalBlogResultCount.toLocaleString("ko-KR")}</dd></div>
          <div><dt>트렌드 지점</dt><dd>{data.totalTrendPointCount.toLocaleString("ko-KR")}</dd></div>
        </dl>
      </div>

      <div className="keyword-run-grid" aria-label="최근 수집 실행 기록">
        <KeywordRunCard kind="blog" title="키워드 블로그 수집" run={data.latestBlogRun} />
        <KeywordRunCard kind="trend" title="검색어 트렌드 수집" run={data.latestTrendRun} />
      </div>

      <div className="keyword-heading">
        <div>
          <span className="section-kicker">KEYWORD LAB</span>
          <h2 id="keyword-inspection-title">키워드별 흐름 비교</h2>
          <p>
            공통·남성 중심·여성 중심 키워드를 블로그 결과와 네이버 검색 관심도로
            나눠 확인합니다. 등록 스타일의 검색 관심도만 일간 랭킹에 반영하며,
            블로그 글 수와 감정은 점수에서 제외합니다.
          </p>
        </div>
      </div>

      <div className="keyword-notice">
        검색 관심도는 실제 검색 횟수가 아니라 “헤어스타일·머리스타일” 기준 그룹과
        비교한 상대값입니다. 가격용 키워드도 평균 가격이 아니라 가격 관련 글을
        따로 검수하기 위한 데이터입니다.
      </div>

      <div className="keyword-filters" aria-label="키워드 필터">
        <label>
          대상
          <select
            value={audience}
            onChange={(event) => setAudience(event.target.value as KeywordAudience | "ALL")}
          >
            <option value="ALL">전체</option>
            <option value="COMMON">공통</option>
            <option value="MALE">남성 중심</option>
            <option value="FEMALE">여성 중심</option>
          </select>
        </label>
        <label>
          용도
          <select
            value={purpose}
            onChange={(event) => setPurpose(event.target.value as KeywordPurpose | "ALL")}
          >
            <option value="ALL">전체</option>
            <option value="DISCOVERY">발견용</option>
            <option value="STYLE">스타일용</option>
            <option value="PRICE">가격용</option>
          </select>
        </label>
      </div>

      <div className="keyword-grid">
        {filteredGroups.map((group) => {
          const trend = trendsByKey.get(group.groupKey);
          return (
            <article className="keyword-card" key={group.groupKey}>
              <div className="keyword-card-tags">
                <span>{audienceLabel[group.audience]}</span>
                <span>{purposeLabel[group.purpose]}</span>
                {group.anchor ? <span>비교 기준</span> : null}
              </div>
              <h3>{group.displayName}</h3>
              <p>{group.keywords.join(" · ")}</p>
              <dl>
                <div>
                  <dt>이번 달 평균 관심도</dt>
                  <dd>{ratioText(trend?.currentMonthAverage ?? null)}</dd>
                </div>
                <div>
                  <dt>이전 달 같은 기간 대비</dt>
                  <dd>{growthText(trend?.growthRate ?? null)}</dd>
                </div>
                <div>
                  <dt>저장된 블로그 글</dt>
                  <dd>{group.blogResultCount.toLocaleString("ko-KR")}</dd>
                </div>
              </dl>
            </article>
          );
        })}
      </div>

      <section className="keyword-results" aria-labelledby="keyword-results-title">
        <div className="collection-list-heading">
          <div>
            <span className="section-kicker">KEYWORD BLOG RESULTS</span>
            <h3 id="keyword-results-title">키워드로 찾은 최근 글</h3>
          </div>
          <p>현재 필터 {filteredResults.length}건</p>
        </div>
        {filteredResults.length > 0 ? (
          <div className="keyword-result-list">
            {filteredResults.map((result) => (
              <article key={result.id} className="keyword-result-card">
                <header>
                  <div>
                    <strong>{result.groupName}</strong>
                    <span>검색어: {result.matchedKeyword}</span>
                  </div>
                  <time dateTime={result.publishedOn}>{result.publishedOn}</time>
                </header>
                <p>{result.contentText}</p>
                <a href={result.sourceUrl} target="_blank" rel="noreferrer">
                  네이버 블로그 원문 보기 <span aria-hidden="true">↗</span>
                </a>
              </article>
            ))}
          </div>
        ) : (
          <div className="collection-empty">
            <strong>선택한 조건의 저장 결과가 없어요.</strong>
            <p>서버 시작 수집을 완료하거나 다른 필터를 선택해 주세요.</p>
          </div>
        )}
      </section>
    </section>
  );
}