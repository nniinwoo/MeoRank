import Link from "next/link";
import type {
  CollectedObservation,
  CollectionInspectionResponse,
  CollectionRunSummary,
} from "@/lib/types";

const dateFormatter = new Intl.DateTimeFormat("ko-KR", {
  dateStyle: "medium",
  timeStyle: "short",
  timeZone: "Asia/Seoul",
});

const statusLabel: Record<CollectionRunSummary["status"], string> = {
  RUNNING: "수집 중",
  COMPLETED: "수집 완료",
  FAILED: "수집 실패",
};

const sentimentLabel: Record<CollectedObservation["sentiment"], string> = {
  POSITIVE: "긍정",
  NEUTRAL: "중립",
  NEGATIVE: "부정",
  UNKNOWN: "감정 미분석",
};

function formatDate(value: string | null) {
  if (!value) {
    return "아직 완료되지 않음";
  }
  return dateFormatter.format(new Date(value));
}

function RunSummaryCard({ run }: { run: CollectionRunSummary }) {
  return (
    <section className="collection-run-card" aria-labelledby="latest-run-title">
      <div className="collection-run-heading">
        <div>
          <span className="section-kicker">LATEST RUN</span>
          <h2 id="latest-run-title">최근 수집 실행</h2>
        </div>
        <span className={`collection-status status-${run.status.toLowerCase()}`}>
          {statusLabel[run.status]}
        </span>
      </div>

      <dl className="collection-metrics">
        <div>
          <dt>API에서 받은 건수</dt>
          <dd>{run.fetchedCount.toLocaleString("ko-KR")}</dd>
        </div>
        <div>
          <dt>새로 저장한 건수</dt>
          <dd>{run.insertedCount.toLocaleString("ko-KR")}</dd>
        </div>
        <div>
          <dt>중복으로 제외한 건수</dt>
          <dd>{run.duplicateCount.toLocaleString("ko-KR")}</dd>
        </div>
      </dl>

      <dl className="collection-run-details">
        <div>
          <dt>수집 범위</dt>
          <dd>{formatDate(run.windowStart)} ~ {formatDate(run.windowEnd)}</dd>
        </div>
        <div>
          <dt>완료 시각</dt>
          <dd>{formatDate(run.finishedAt)}</dd>
        </div>
        <div>
          <dt>실행 키</dt>
          <dd><code>{run.runKey}</code></dd>
        </div>
      </dl>
    </section>
  );
}

function ObservationCard({ observation }: { observation: CollectedObservation }) {
  return (
    <article className="observation-card">
      <header>
        <div>
          <Link href={`/styles/${encodeURIComponent(observation.styleSlug)}`}>
            {observation.styleName}
          </Link>
          <span>{sentimentLabel[observation.sentiment]}</span>
        </div>
        <time dateTime={observation.observedAt}>
          {formatDate(observation.observedAt)}
        </time>
      </header>
      <p>{observation.contentText}</p>
      <footer>
        <span>
          {observation.engagementCount > 0
            ? `반응 ${observation.engagementCount.toLocaleString("ko-KR")}건`
            : "반응 수 미제공"}
        </span>
        {observation.sourceUrl ? (
          <a
            href={observation.sourceUrl}
            target="_blank"
            rel="noreferrer"
            aria-label={`${observation.styleName} 네이버 블로그 원문 새 창에서 보기`}
          >
            원문 보기 <span aria-hidden="true">↗</span>
          </a>
        ) : (
          <span>원문 링크 없음</span>
        )}
      </footer>
    </article>
  );
}

export function CollectionDashboard({
  data,
}: {
  data: CollectionInspectionResponse;
}) {
  return (
    <section className="collection-section optional-observation-section">
      <div className="collection-hero">
        <div>
          <span className="section-kicker">OPTIONAL STYLE OBSERVATIONS</span>
          <h1>스타일별 직접 관측은<br /><em>선택 기능이에요.</em></h1>
          <p>
            이 영역은 NAVER_BLOG_COLLECT_ON_STARTUP=true로 따로 실행하는
            기존 스타일별 블로그 수집 결과입니다. 위 키워드·검색 관심도 수집과
            DAILY_V2 랭킹에는 사용하지 않으므로 0건이어도 현재 랭킹은 정상입니다.
          </p>
          <div className="collection-actions">
            <Link href="/">메인으로 돌아가기</Link>
            <a
              href="http://localhost:8080/h2-console"
              target="_blank"
              rel="noreferrer"
            >
              H2 관리 화면 <span aria-hidden="true">↗</span>
            </a>
          </div>
        </div>
        <div className="collection-total">
          <span>선택형 observations</span>
          <strong>{data.totalObservationCount.toLocaleString("ko-KR")}</strong>
          <small>{data.sourceName}</small>
        </div>
      </div>

      {data.latestRun ? (
        <RunSummaryCard run={data.latestRun} />
      ) : (
        <div className="collection-empty">
          <strong>선택형 수집을 실행하지 않았어요.</strong>
          <p>0건이어도 위 키워드·트렌드 수집과 DAILY_V2 랭킹에는 문제가 없습니다.</p>
        </div>
      )}

      <section className="collection-observations" aria-labelledby="observations-title">
        <div className="collection-list-heading">
          <div>
            <span className="section-kicker">RECENT OBSERVATIONS</span>
            <h2 id="observations-title">선택형 스타일 관측 데이터</h2>
          </div>
          <p>최신순 최대 50건</p>
        </div>

        <div className="collection-notice">
          현재 네이버 검색 API는 반응 수와 감정 값을 제공하지 않습니다.
          따라서 0과 UNKNOWN은 부정 반응이 아니라 “아직 측정하지 않음”을 뜻합니다.
        </div>

        {data.observations.length > 0 ? (
          <div className="observation-list">
            {data.observations.map((observation) => (
              <ObservationCard key={observation.id} observation={observation} />
            ))}
          </div>
        ) : (
          <div className="collection-empty">
            <strong>선택형 관측 데이터가 없어요.</strong>
            <p>랭킹에 사용 중인 키워드·트렌드 데이터는 위에서 확인할 수 있습니다.</p>
          </div>
        )}
      </section>
    </section>
  );
}
