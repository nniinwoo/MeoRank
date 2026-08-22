# 머랭 랭킹 산정 규칙

이 문서는 수집 관측 데이터로 일간 랭킹 스냅샷을 만드는 현재 규칙과 재실행 정책을 기록합니다.

> 네이버 블로그와 검색어 트렌드 수집은 기본 비활성이며 서버 시작 시 1회만 실행합니다. 키워드 분석을 켜고 트렌드 수집에 성공하면 등록 스타일의 `DAILY_V2`를 자동 생성하지만 정기 일정·주간·월간 실제 생성과 AI 감정 분석은 아직 없습니다.

## 1. 현재 구현 범위

```text
NAVER_BLOG_COLLECT_ON_STARTUP=true
      ↓ 서버 시작 시 서울 시간 오늘, 스타일별 1회 검색
NaverBlogDailyCollectionRunner → NaverBlogObservationCollector
      ↓

등록된 DataSource + sourceKey/runKey + 수집 구간
                 ↓
CollectionRunLifecycleService (REQUIRES_NEW)
                 ↓ RUNNING 행 독립 커밋
ObservationCollector (네이버 실제 구현 또는 테스트 구현, DB 트랜잭션 밖)
                 ↓
ObservationPersistenceService (관측 저장 트랜잭션)
                 ├─ 전체 성공: observations + COMPLETED 커밋
                 └─ 실패: observations 전체 롤백
                                ↓
CollectionRunLifecycleService (REQUIRES_NEW)
                                ↓ FAILED 독립 커밋

observations
      ↓ 서울 시간 기준 일간 집계
ranking_snapshots (DAILY_V1)
      ↓
GET /api/rankings?period=daily

NAVER_KEYWORD_ANALYSIS_ON_STARTUP=true
      ↓ 키워드 블로그는 중복 제거 후 검수용 저장
      ↓ 검색어 트렌드는 기준 그룹 대비 정규화
search_trend_points
      ↓ STYLE 목적 + hair_styles 연결 그룹만 계산
SearchTrendRankingGenerationService
      ↓ 이번 달 관심도 80점 + 전월 동기 증감 보정 ±20점
ranking_snapshots (DAILY_V2)
```

- 수집·랭킹 생성 서비스를 호출하는 공개 API나 자동 스케줄러는 없습니다. 스타일 관측은 `NAVER_BLOG_COLLECT_ON_STARTUP`, 키워드 블로그·검색 관심도와 `DAILY_V2`는 `NAVER_KEYWORD_ANALYSIS_ON_STARTUP`으로 명시적으로 켠 서버 시작 시 한 번 실행됩니다.
- 일간 랭킹 생성만 구현했습니다. 주간·월간 기존 API 행은 데모 시드입니다.
- 실행 시작·실패 기록과 관측 저장은 서로 다른 Spring 빈에 두어 같은 클래스 내부 호출로 트랜잭션 프록시가 무시되는 문제를 피합니다.
- 프로세스가 강제 종료되어 RUNNING 행이 남는 경우를 자동 복구하는 기능은 아직 없습니다.

## 2. 저장 데이터와 상태

| 개념 | 테이블 | 핵심 값 |
|---|---|---|
| 데이터 출처 | data_sources | 출처 키, 표시 이름, 종류, 활성 여부 |
| 수집 실행 | collection_runs | 출처, 실행 키, 구간, 상태, 처리 건수, 시작·종료 시각, 안전한 오류 메시지 |
| 관측 데이터 | observations | 출처, 외부 ID, 내용 지문, 스타일, 관측 시각, 내용, 선택적 원문 URL, 반응 수, 입력 감정 |
| 키워드 카탈로그 | search_keyword_groups, search_keywords | 대상, 용도, 기준 그룹, 대표어와 동의어, 선택적 스타일 연결 |
| 키워드 블로그 검수 | keyword_blog_results | 그룹, 실제 검색어, 작성일, 제목·요약, 원문 URL, 정규화 내용 지문 |
| 검색 관심도 입력 | search_trend_points | 그룹, 날짜, 원본·기준·정규화 비율, 시간 단위, 검색자 성별 |
| 랭킹 결과 | ranking_snapshots | 기준일, 순위, 점수, 순위 변화, 관심도·증감률, 산정 버전, 생성 시각 |

수집 실행 상태는 다음과 같습니다.

- RUNNING: 실행 이력을 먼저 커밋했으며 수집 또는 저장이 진행 중입니다.
- COMPLETED: 관측 저장과 처리 건수 갱신이 같은 트랜잭션으로 완료됐습니다.
- FAILED: 수집기·검증·저장 실패 후 별도 트랜잭션으로 종료 시각과 오류 분류를 기록했습니다.

실패 메시지는 고정된 오류 분류와 안전한 검증 사유만 저장합니다. 예외 원문, API 키, 관측 원문 전체, 외부 식별자나 스타일 slug 값은 저장하지 않습니다.

## 3. 수집 결과 검증

관측 항목은 저장 전에 전부 검증합니다.

- observedAt: windowStart 이상, windowEnd 미만
- externalId: 공백 불가, 정리 후 최대 160자
- hairStyleSlug: 공백 불가, 정리 후 최대 80자
- contentText: 공백 불가, 최대 2,000자
- sourceUrl: 선택 값, 값이 있으면 공백 불가, 정리 후 최대 1,000자
- engagementCount: 0 이상
- sentiment: null 불가
- 스타일 slug: hair_styles에 존재해야 함
- 수집기 반환값: 목록과 각 항목 모두 null 불가

하나라도 실패하면 해당 실행의 관측 저장 트랜잭션 전체를 롤백하고 실행 상태를 FAILED로 바꿉니다. fetched_count는 목록 크기를 기록하지만 inserted_count와 duplicate_count는 0으로 정리합니다.
### 네이버 블로그 관측 변환

- 검색어: `hair_styles.name`, 정렬은 최신 날짜순
- 수집 범위: NAVER 응답의 `postdate`가 서울 시간 기준 요청일과 같은 항목
- observedAt: API가 시각을 주지 않으므로 작성일 00:00(Asia/Seoul)
- contentText: 제목과 설명의 검색 강조용 HTML 태그를 제거하고 HTML entity와 연속 공백을 정리한 값
- sourceUrl: API가 반환한 블로그 원문 링크
- externalId: `스타일 slug | sourceUrl`의 SHA-256 앞에 `naver-blog:`를 붙인 값
- engagementCount: API가 값을 제공하지 않으므로 0
- sentiment: AI 분석을 하지 않으므로 UNKNOWN

같은 블로그가 여러 스타일 검색 결과에 나오면 스타일별 관측은 각각 보존하고, 같은 스타일·원문 링크를 다시 처리하면 외부 ID 중복으로 건너뜁니다. 작성 시각이 없어 최신성 점수는 해당 날짜의 00:00 기준이며, UNKNOWN은 DAILY_V1의 중립 기준 0.5를 사용합니다. 이 기존 스타일별 블로그 수집은 DAILY_V1 생성을 자동 호출하지 않습니다. 별도의 키워드 검색어 트렌드 시작 수집만 완료 후 DAILY_V2 생성을 호출합니다.


## 4. 중복·동시 실행·재시도 정책

중복 경계는 다음과 같습니다.

1. 실행 키: data_source_id + run_key 고유
2. 외부 ID: data_source_id + external_id 고유
3. 내용 지문: data_source_id + fingerprint 고유

동일 출처와 run_key가 이미 있으면 상태가 RUNNING, COMPLETED, FAILED 중 무엇이든 수집기를 다시 호출하지 않고 기존 실행을 반환합니다. 실패 이력을 덮어쓰지 않기 위해 **실패한 실행도 재사용하며, 재시도하려면 새 run_key를 사용**합니다.

동시에 같은 run_key를 시작하면 DB 고유 제약으로 하나만 RUNNING 행을 만들고 다른 요청은 생성된 행을 다시 조회합니다. 서로 다른 실행이 같은 관측을 동시에 저장해 고유 제약 경쟁이 발생하면, 패배한 관측 트랜잭션을 롤백한 뒤 한 번 새 트랜잭션으로 재검사합니다. 이미 저장된 관측은 중복 건수로 처리합니다. 두 번째 시도도 실패하면 제약 상세를 노출하지 않고 안전한 저장 오류로 FAILED를 기록합니다.

복잡한 분산 락, 메시지 큐와 외부 락 서비스는 사용하지 않습니다.

### 내용 지문

```text
스타일 slug | 초 단위 관측 시각 | 정규화된 내용
```

위 값을 연결해 SHA-256으로 계산합니다. 내용은 Unicode NFKC 적용, 소문자 변환, 연속 공백 축소와 앞뒤 공백 제거를 거칩니다.

## 5. 일간 집계 기준

- 시간대: Asia/Seoul
- 포함 구간: 기준일 00:00 이상, 다음 날 00:00 미만
- 스타일 단위: observations.hair_style_id
- 미래 날짜: 아직 완료되지 않은 하루가 최신 랭킹을 덮지 않도록 생성 거부
- 입력 0건: 기존 스냅샷을 삭제하지 않고 실패
- 같은 기준일 재생성: 기존 DAILY 행을 교체하며 순위·점수·지표는 같은 입력에서 동일
- 순위 고유성: period + snapshot_date + rank_number DB 고유 제약
- 순위 변화: 가장 최근의 이전 일간 순위에서 현재 순위를 뺀 값, 이전 순위가 없으면 0

재생성할 때 계산 결과는 같지만 생성 시각과 DB 행 식별자는 새로 만들어집니다.

## 6. DAILY_V1 점수 공식

| 기호 | 의미 |
|---|---|
| M | 관측 행 수 |
| E | engagement_count 합계 |
| P | POSITIVE 관측 수 |
| K | UNKNOWN을 제외한 감정 관측 수 |
| R | 하루 안에서 관측 시각의 0~1 진행 비율 평균 |

```text
언급량 점수 = M / max(M) × 50
반응 점수   = log(1 + E) / max(log(1 + E)) × 20
긍정 점수   = (K > 0 ? P / K : 0.5) × 20
최신성 점수 = R × 10

최종 점수 = 언급량 점수 + 반응 점수 + 긍정 점수 + 최신성 점수
```

- 반응 수가 모든 스타일에서 0이면 반응 점수는 모두 0점입니다.
- 최종 점수는 소수 둘째 자리, 긍정 비율은 소수 넷째 자리로 반올림합니다.
- 정렬은 최종 점수 내림차순 → 언급량 내림차순 → 스타일 이름 오름차순입니다.
- UNKNOWN만 있으면 긍정 비율은 중립 기준값 0.5입니다.

## 7. DAILY_V2 검색 관심도 점수 공식

대상은 `purpose=STYLE`, `enabled=true`이며 `hair_styles`에 연결된 키워드 그룹입니다. 현재는 쉐도우펌, 레이어드컷, 빌드펌, 콤마헤어, 허쉬컷 5개입니다. 블로그 행 수, 반응 수와 감정은 입력하지 않습니다.

| 기호 | 의미 |
|---|---|
| I | 기준일이 속한 달 1일부터 기준일까지의 `normalized_ratio` 평균 |
| Imax | 같은 생성에 포함된 스타일 중 가장 큰 I |
| G | 이전 달 1일부터 같은 일자까지의 평균 대비 I 증감률. 비교값이 없거나 0이면 보정 0 |

```text
관심도 점수 = I / Imax × 80
증감 보정   = clamp(G, -100, 100) / 100 × 20
최종 점수   = clamp(관심도 점수 + 증감 보정, 0, 100)
```

- 최종 점수 내림차순 → I 내림차순 → 스타일 이름 오름차순으로 정렬합니다.
- 같은 날짜를 재생성하면 기존 DAILY 행을 교체해 중복되지 않습니다.
- `rankChange`는 가장 최근의 이전 `DAILY_V2` 순위와만 비교하며 데모나 `DAILY_V1`과 비교하지 않습니다.
- 첫 `DAILY_V2` 생성 시 일간 `DEMO_SEED_V1` 행을 제거해 더 최신 날짜의 데모가 실제 수집 스냅샷을 가리지 않게 합니다. 주간·월간 데모는 유지합니다.
- API는 `trendInterest`와 `trendGrowthRate`를 제공하고, 의미가 없는 `mentionCount`와 `positiveRatio`는 null로 반환합니다.

## 8. 산정 이력 설계

별도 이력 테이블 없이 기존 스냅샷의 다음 값으로 계산 근거를 추적합니다.

- scoring_version: 관측 기반 일간은 DAILY_V1, 검색 관심도 기반 일간은 DAILY_V2
- trend_interest, trend_growth_rate: DAILY_V2의 현재 관심도 평균과 전월 동기 증감률
- created_at: 한 번의 생성에서 모든 랭킹 행이 공유하는 생성 시각
- snapshot_date: 집계 대상 날짜이며 서울 시간 하루 범위를 뜻함

기존 snapshot_date와 created_at이 이미 필요한 정보를 가지고 있어 새 이력 테이블은 현재 규모에 비해 과도하다고 판단했습니다. API 응답도 scoringVersion, generatedAt, snapshotDate를 제공합니다. 백엔드 데모 시드는 DEMO_SEED_V1, 프런트엔드 장애 대체 데이터는 FRONTEND_DEMO_V1로 구분합니다.

## 9. V2 적용 판단

안정화 시점의 Git 이력에는 V1만 있었고 V2는 미추적 파일이었습니다. Git 원격과 배포 설정이 없고 이 환경에는 Docker와 영속 PostgreSQL도 없어, 확인 가능한 V2 적용은 종료 후 사라지는 H2 테스트뿐이었습니다. 따라서 첫 커밋 전에 V2 안에서 다음을 함께 정리했습니다.

- 수집 기반 테이블과 고유 제약
- ranking_snapshots.scoring_version
- 같은 기간·날짜의 rank_number 고유 제약

V2는 첫 기능 커밋에 포함되었으므로 이후에는 수정하지 않습니다. 네이버 출처 등록과 선택적 원문 URL 컬럼은 새 V3 마이그레이션에 추가했습니다.

## 10. 키워드 탐색 데이터와 랭킹의 경계

`NAVER_KEYWORD_ANALYSIS_ON_STARTUP=true`이면 서울 시간의 완료된 어제를 기준으로 두 수집을 순서대로 실행합니다.

- 키워드 블로그: 이번 달 1일부터 어제까지 등록 검색어를 조회합니다. 그룹·원문 URL 외부 ID와 NFKC·소문자·공백 정리 후 SHA-256 내용 지문을 함께 사용해 URL이 다르더라도 내용이 같은 글은 그룹당 한 건만 저장합니다. `매직`은 헤어 문맥 검색어로 교체합니다. 투블럭은 단독 검색어를 제거하고 문맥이 포함된 검색어만 사용하며, 장난감 표식을 먼저 거부한 뒤 미용실·헤어·머리·커트 등 머리 문맥이 하나 이상 있는 결과만 저장합니다.
- 검색어 트렌드: 이전 달 1일부터 어제까지 일간 비율을 조회합니다. API의 그룹 제한에 맞춰 “헤어스타일·머리스타일” 기준 그룹 1개와 후보 4개씩 호출하고, 같은 날짜의 `후보 raw_ratio / 기준 anchor_ratio × 100`을 `normalized_ratio`로 저장합니다.
- 카탈로그 용도: 넓은 주제는 발견용, 구체적인 이름은 스타일용, 비용 관련 검색어는 가격용입니다. 대상의 공통·남성 중심·여성 중심은 검색어를 정리하기 위한 분류이며 실제 검색자의 성별을 확정하는 값이 아닙니다.
- 확인 화면: `/collections`의 이번 달 평균과 이전 달 같은 기간 대비 증감은 저장된 일간 `normalized_ratio`의 평균으로 계산합니다. 이는 실제 검색 횟수가 아니라 기준 그룹 대비 상대 관심도입니다.

`keyword_blog_results`는 발견·근거 확인용이며 랭킹 입력이 아닙니다. `search_trend_points`는 전체를 무조건 쓰지 않고 STYLE 목적이며 실제 스타일에 연결된 그룹만 `DAILY_V2`에 사용합니다. 블로그 제목·요약을 사용자 리뷰나 감정 분석으로 해석하지 않고 가격용 결과로 평균 가격을 계산하지 않습니다. 유사 문구·작성자 스팸 보정 전에는 블로그 건수를 점수에 추가하지 않습니다.

## 11. H2와 PostgreSQL 차이 및 남은 범위

현재 자동 테스트는 PostgreSQL 호환 모드 H2에서 실행됩니다. PostgreSQL에서도 같은 고유 제약과 트랜잭션 정책을 사용하도록 SQL을 작성했지만, 실제 PostgreSQL 동시성 통합 테스트는 아직 없습니다. 락 대기 시간, 교착 상태 판정과 제약 예외 변환은 운영 전 Testcontainers 또는 CI PostgreSQL로 다시 검증해야 합니다.

아직 구현하지 않은 기능은 다음과 같습니다.

- 네이버 외 추가로 허가된 공식 API별 수집 어댑터
- 자동 수집·일간·주간·월간 스케줄러
- AI 감정 분석과 모델 신뢰도 저장
- 코드 카탈로그 밖의 새 스타일 자동 추출·승인과 키워드 관리 화면
- 출처별 가중치, 유사 문구·작성자·스팸 중복 완화
- 오래 남은 RUNNING 실행 복구와 운영 알림
- 실제 원문의 보관·삭제·비식별화 정책

테스트 데이터로 생성한 점수를 실제 대중 선호도나 사용자 리뷰 평점으로 해석하면 안 됩니다. 머랭쿠키도 트렌드 점수를 0~5개로 환산한 표시입니다.
