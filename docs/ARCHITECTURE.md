# 머랭 아키텍처

이 문서는 실제 코드로 동작하는 **As-Is**와 앞으로 만들 목표인 **To-Be**를 구분합니다.

## As-Is: 현재 구현된 구조

### 전체 요청 흐름

```text
Next.js 클라이언트
        ↓ HTTP GET
Spring Boot REST API
        ↓
Service → Spring Data JPA Repository
        ↓
H2(기본 로컬 프로필) 또는 PostgreSQL(prod 프로필)
```

프런트엔드와 백엔드는 같은 저장소에 있지만 별도 프로세스로 실행됩니다. “모놀리식 백엔드”는 랭킹, 스타일, 설정을 하나의 Spring Boot 애플리케이션에 둔다는 뜻이며 Next.js까지 하나의 실행 파일로 합친다는 뜻이 아닙니다.

### 랭킹 조회와 장애 대체

```text
Next.js RankingBoard
        ↓ GET /api/rankings?period=...
Spring Boot → JPA → ranking_snapshots + hair_styles
        ↓ 성공
백엔드 응답으로 화면 표시

        └─ 네트워크 오류·비정상 HTTP·4초 타임아웃
                         ↓
             frontend/src/lib/mock-data.ts
                         ↓
             프런트엔드 데모 랭킹 표시
```

백엔드 응답의 `isDemo=false`는 프런트엔드 대체 데이터가 사용되지 않았다는 뜻입니다. 기본 H2 프로필의 DB 행 자체는 `DemoDataInitializer`가 넣은 데모 시드이므로 실제 외부 수집 결과가 아닙니다.

### 스타일 검색·필터 흐름

```text
Next.js StyleCatalog
        ↓ GET /api/styles?query=...&category=...&lengthType=...
HairStyleController → HairStyleService → HairStyleRepository
        ↓
hair_styles 조건 검색 결과
        ↓
프런트엔드 slug 이미지 매핑 → 스타일 카드
```

- `query`는 이름과 태그를 부분 검색하고, `category`와 `lengthType`은 정확히 일치하는 값을 필터링합니다.
- 세 파라미터는 모두 선택 사항이며 함께 사용할 수 있습니다.
- 화면은 펌·커트·스타일링과 숏·미디엄·롱 버튼을 API 파라미터에 연결합니다.
- 요청 중에는 로딩, 실패하면 오류와 재시도, 결과가 빈 배열이면 검색 결과 없음 상태를 표시합니다.
- 스타일 API에는 프런트엔드 데모 대체를 적용하지 않으므로 백엔드 장애가 화면의 오류 상태로 드러납니다.

### 스타일 상세 조회 흐름

```text
랭킹 자세히 보기 또는 StyleCatalog 카드
        ↓ /styles/[slug]
Next.js 동적 상세 페이지
        ↓ GET /api/styles/{slug}
Spring Boot → JPA → hair_styles
        ↓
프런트엔드 slug 이미지 매핑 + 상세 정보 표시
```

상세 페이지는 AI 이미지, 이름, 설명, 카테고리, 길이, 손질 난이도와 태그를 표시하고 AI 이미지가 참고용임을 안내합니다. Next.js 경로 전환 중에는 로딩 화면을, 비정상 API 응답에는 오류와 재시도를, 존재하지 않는 slug에는 전용 404 화면을 표시합니다. 뒤로 가기 버튼과 홈의 스타일 목록으로 이동하는 링크도 제공합니다.

### 수집 데이터 기반과 일간 랭킹 생성

```text
NaverBlogDailyCollectionRunner (환경 변수로 켠 경우 서버 시작 시 1회)
        ↓ 서울 시간 오늘, 등록된 스타일별 검색
NaverBlogDailyCollectionService
        ↓
NaverBlogObservationCollector → NAVER API HUB Blog Search API
        ↓ title/description 태그 정리, 날짜 필터, 링크 기반 외부 ID
ObservationIngestionService (조정자, 트랜잭션 없음)
        ↓
CollectionRunLifecycleService.start (REQUIRES_NEW)
        ↓ collection_runs RUNNING 독립 커밋
ObservationCollector (네이버 실제 구현 또는 테스트 구현)
        ↓
ObservationPersistenceService (관측 저장 트랜잭션)
        ├─ 입력 전체 검증
        ├─ 외부 ID·내용 지문 중복 처리
        └─ observations 저장 + COMPLETED 갱신
                         ↓ 성공 시 함께 커밋

수집기·검증·저장 실패
        ↓ 관측 저장 전체 롤백
CollectionRunLifecycleService.markFailed (REQUIRES_NEW)
        ↓ FAILED + 종료 시각 + 안전한 오류 분류 커밋

observations → DailyRankingGenerationService
        ↓ 서울 시간 일간 집계, 미래 날짜 거부
ranking_snapshots (DAILY_V1)
        ↓
GET /api/rankings?period=daily
```

같은 출처·실행 키는 상태와 관계없이 기존 실행을 재사용합니다. FAILED 실행도 감사 이력을 덮어쓰지 않으며 재시도에는 새 runKey가 필요합니다. 동시 실행은 DB 고유 제약으로 단일 실행을 보장하고, 서로 다른 실행이 같은 관측을 경쟁 저장하면 패배한 트랜잭션을 롤백한 뒤 한 번 재검사해 중복으로 처리합니다. 원래 예외 메시지와 데이터 값은 실패 이력에 저장하지 않습니다.

기존 스타일 관측과 키워드 분석은 모두 기본 비활성이며 환경 변수로 허용한 서버 시작 시 한 번 실행됩니다. 인증 없는 수동 실행 API와 스케줄러는 없습니다. 기존 `observations` 기반 `DAILY_V1` 서비스는 유지하지만 키워드 시작 흐름은 검색 관심도 수집 완료 후 `DAILY_V2`를 생성합니다. 블로그 원본은 랭킹에 넣지 않으며 API가 제공하지 않는 반응·감정을 추정하지 않습니다.

### 키워드 탐색과 검색 관심도 수집

```text
KeywordCatalogInitializer
        ↓ 39개 그룹: 공통·남성 중심·여성 중심 × 발견용·스타일용·가격용
search_keyword_groups + search_keywords
        ├─ NaverKeywordBlogCollector → Blog Search API
        │      ↓ 그룹+원문 URL+동일 내용 지문 중복 제거
        │   keyword_blog_results ──→ 발견·근거 확인 전용
        └─ NaverSearchTrendCollector → Search Trend API
               ↓ 기준 그룹 1개 + 후보 4개씩 호출
               ↓ 기준 그룹 대비 비율로 배치 간 정규화
            search_trend_points
               ↓ STYLE 목적 + hair_styles 연결 그룹만 선택
        SearchTrendRankingGenerationService
               ↓ 이번 달 관심도 80점 + 전월 동기 증감 보정 ±20점
        ranking_snapshots (DAILY_V2)
               ↓ 일간 데모 시드 교체
        GET /api/rankings?period=daily
```

키워드 블로그는 이번 달 1일부터 완료된 어제까지, 검색 관심도는 이전 달 1일부터 어제까지를 일간 단위로 수집합니다. `매직`처럼 모호한 별칭은 헤어 문맥 검색어로 바꿉니다. 투블럭은 단독 검색어를 제거하고 `남자 투블럭`, `투블럭 헤어`, `투블럭 커트`만 사용하며, 저장 전 장난감 표식을 거부하고 머리 문맥이 있는지 확인합니다. 동일 URL뿐 아니라 NFKC·소문자·공백 정리 후 SHA-256 내용 지문이 같은 글도 그룹 안에서 건너뜁니다. 가격용 결과는 평균 가격이 아니라 검수 자료입니다.

검색 관심도 `ratio`는 실제 검색 횟수가 아니므로 “헤어스타일·머리스타일” 기준 그룹 대비 `normalized_ratio`를 사용합니다. `DAILY_V2`는 현재 스타일 DB에 연결된 5개 STYLE 그룹만 계산하고 블로그 행 수와 감정은 입력에서 제외합니다. 같은 날짜 재생성은 기존 일간 행을 교체하며 이전 `DAILY_V2` 대비 `rankChange`를 계산합니다.

### 로컬 수집 데이터 확인 흐름

```text
Next.js /collections
        ├─ GET /api/collections/naver-keywords?limit=50
        │      ↓ 상단: DAILY_V2 입력인 키워드 사전·블로그 검수 결과·검색 관심도·수집 실행 이력
        └─ GET /api/collections/naver-blog?limit=50
               ↓ 하단: 선택형 스타일 observations·실행 이력 (0건이어도 DAILY_V2와 무관)
읽기 전용 서비스 → 로컬 검수 화면

Next.js 홈 /#ranking
        ↓ GET /api/rankings?period=daily
DAILY_V2이면 현재 1위 수집 지표 + slug에 맞춘 AI 참고 이미지 카드 표시
        ↓ 나머지 순위 행과 검색 관심도·전월 동기 증감률 표시
브라우저 /h2-console
        ↓ 로컬 H2에 직접 연결
개발자가 수집·키워드·트렌드 테이블 SQL 조회
```

두 수집 조회 API는 개발 중 실제 저장값을 확인하는 읽기 전용 경계입니다. 응답에는 API 키, 외부 ID, 내용 지문과 내부 실패 메시지를 포함하지 않습니다. 화면도 제목·요약을 사용자 리뷰나 전체 본문으로, 상대 관심도를 실제 검색 횟수로 표현하지 않습니다. `limit`은 1~100입니다.

기본 로컬 프로필에서는 `COLLECTION_INSPECTION_ENABLED=true`와 H2 Console이 활성화됩니다. `/collections`는 직접 주소로 접근하며 전역 사용자 메뉴에는 노출하지 않습니다. `prod`는 조회 API를 기본 `false`, H2 Console을 비활성화합니다. 인증 없는 수동 실행 API는 제공하지 않습니다.

### 현재 데이터 모델

```text
data_sources (1) ─── (N) collection_runs
                            ├── (N) observations (N) ─── (1) hair_styles
                            ├── (N) keyword_blog_results
                            └── (N) search_trend_points

search_keyword_groups (1) ─── (N) search_keywords
          │      │
          │      ├── (N) keyword_blog_results
          │      └── (N) search_trend_points
          └── (0..1) hair_styles ─── (N) ranking_snapshots
```

| 테이블 | 역할 | 주요 제약 |
|---|---|---|
| `hair_styles` | 스타일 이름, slug, 카테고리, 길이, 설명, 관리 난이도, 톤, 태그 | `slug` 고유 |
| `data_sources` | 수집 출처의 키, 종류와 활성 상태 | `source_key` 고유 |
| `collection_runs` | 출처별 수집 구간, 상태, 처리 건수, 종료 시각과 안전한 오류 분류 | `data_source_id + run_key` 고유 |
| `observations` | 출처에서 관측한 스타일 언급, 선택적 원문 URL, 반응 수와 현재 입력 감정 값 | 출처별 `external_id`, 출처별 `fingerprint` 고유 |
| `search_keyword_groups` | 비교 개념, 대상, 용도, 선택적 스타일 연결과 기준 그룹 여부 | `group_key` 고유 |
| `search_keywords` | 그룹에 속한 띄어쓰기·유사 검색어 | 그룹·검색어 고유 |
| `keyword_blog_results` | 키워드별 제목·요약, 작성일, 원문 URL, 실제 검색어와 내용 지문 | 그룹·외부 ID, 그룹·내용 지문 각각 고유 |
| `search_trend_points` | 날짜별 원본 비율, 기준 비율과 정규화 비율 | 그룹·날짜·단위·검색자 성별 고유 |
| `ranking_snapshots` | 스타일별 기간·날짜의 순위, 점수, 검색 관심도·증감률, 산정 버전과 생성 시각 | 스타일·기간·날짜 및 기간·날짜·순위 각각 고유 |

`observations`는 `DAILY_V1` 입력이고 `keyword_blog_results`는 발견·근거 확인 전용입니다. `search_trend_points` 중 STYLE 목적이며 `hair_styles`에 연결된 그룹만 `DAILY_V2` 입력입니다. Flyway V1은 핵심 테이블, V2는 수집 기반, V3는 네이버 출처, V4는 키워드·검색 관심도, V5는 블로그 내용 지문과 검색 관심도 랭킹 근거 컬럼을 구성합니다. JPA는 H2와 PostgreSQL에서 `validate`로 확인합니다.

현재 `hair_styles`에는 이미지 경로나 바이너리를 저장하지 않습니다. 화면 이미지는 `frontend/src/lib/style-images.ts`가 스타일 slug를 `frontend/public/images/hairstyles`의 파일 경로에 매핑합니다.

### 로컬과 운영 프로필

| 구분 | 기본 로컬 | `prod` |
|---|---|---|
| DB | 메모리 H2(PostgreSQL 호환 모드) | PostgreSQL |
| 접속 설정 | `application.yml`의 고정 로컬 값 | `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` |
| 데모 시드 | 항상 활성화 | `SEED_DEMO_DATA`, 기본 `false` |
| H2 Console | `/h2-console` 활성 | 비활성 |
| 읽기 전용 수집·키워드 조회 API | 기본 활성 | `COLLECTION_INSPECTION_ENABLED`, 기본 `false` |
| 데이터 수명 | 서버 종료 시 소멸 | PostgreSQL 볼륨·서버 정책에 따라 유지 |
| Flyway/JPA | Flyway 사용, JPA validate | Flyway 사용, JPA validate |

현재 자동 테스트는 PostgreSQL 호환 모드 H2에서 중복·동시성까지 검증합니다. SQL과 트랜잭션 경계는 PostgreSQL에서도 같은 제약을 사용하지만 실제 PostgreSQL의 락 대기·교착 판정은 아직 자동 검증하지 않았으며 운영 전 Testcontainers 또는 CI PostgreSQL 검증이 필요합니다.

### CORS 경계

Spring Boot의 CORS 설정은 `/api/**`에만 적용되고 허용 Origin은 `FRONTEND_ORIGIN` 한 개, 기본값은 `http://localhost:3000`입니다. 현재 브라우저가 호출하는 기능은 조회뿐이므로 허용 메서드는 `GET`으로 유지합니다. Swagger UI, Actuator와 로컬 H2 Console은 이 API CORS 매핑 대상이 아닙니다.

### 아직 없는 구성

인증된 수동 실행 API, 자동 스케줄러, 발견용 글의 새 스타일 자동 추출·승인, 유사 문구 기반 근접 중복·작성자 스팸 보정, AI 감정 분석, 주간·월간 실제 생성과 최근 성공 랭킹 유지 정책은 없습니다. 일간 `DAILY_V2`만 검색 관심도 수집과 연결됐으며 YouTube·X 등 다른 공식 API 어댑터도 없습니다.

## To-Be: 목표 설계

> 아래 흐름은 구현 완료가 아닌 목표입니다. 외부 서비스의 이용 약관, API 사용 권한, 비용과 개인정보 정책을 확인한 뒤 단계적으로 개발합니다.

```text
네이버·YouTube·X 등 허가된 공식 API
                 ↓
          원문 수집 및 저장
                 ↓
        정규화·중복 제거·검수
                 ↓
             감정 분석
                 ↓
       정기 배치 집계 및 점수화
                 ↓
 PostgreSQL 실제 지표·랭킹 스냅샷
                 ↓
        Spring Boot REST API
                 ↓
          Next.js 사용자 화면
```

목표 구조에서는 다음 책임을 추가합니다.

1. **수집 확장**: 현재 네이버 블로그 어댑터를 자동 일정과 추가 허가 출처로 확장하고, 출처·외부 식별자·수집 시각·검색 키워드·원문 보존 정책을 운영 수준으로 정합니다.
2. **정규화·중복 제거**: 같은 게시물과 같은 헤어스타일 표현을 하나의 기준으로 연결합니다.
3. **감정 분석**: 긍정·중립·부정 결과와 모델 버전을 저장해 재현 가능하게 만듭니다.
4. **배치**: 일간·주간·월간 단위로 언급량, 증가율, 반응을 계산합니다.
5. **실제 랭킹 생성**: 계산 근거와 데이터 수를 포함한 스냅샷을 저장합니다.
6. **최근 랭킹 유지**: 수집이나 배치가 실패하면 새 결과를 만들지 않고 마지막으로 성공한 실제 스냅샷을 제공합니다.

현재 프런트엔드 데모 대체 기능은 백엔드 장애 시 화면을 유지하기 위한 장치입니다. To-Be의 “최근 실제 랭킹 유지”는 서버가 검증된 과거 스냅샷을 제공하는 별도 정책이므로 서로 다릅니다.
