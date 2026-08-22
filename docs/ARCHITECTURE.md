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

네이버 블로그 실제 어댑터는 구현됐지만 기본값은 비활성이고, 환경 변수로 허용한 서버 시작 시 한 번만 실행됩니다. 실행용 공개 API와 스케줄러는 없습니다. 외부 호출에는 기본 연결 3초·응답 10초 제한을 적용하고 두 값은 양의 Duration 환경 변수로 조정합니다. 네이버 API가 제공하지 않는 반응 수와 감정은 각각 0과 UNKNOWN으로 저장하며 AI 분석 결과로 표현하지 않습니다. 테스트 수집기의 fixture 값도 실제 수집으로 표현하지 않습니다. 자세한 검증·점수·재실행 규칙은 [랭킹 산정 규칙](RANKING_MODEL.md)에 기록합니다.

### 로컬 수집 데이터 확인 흐름

```text
Next.js /collections
        ↓ GET /api/collections/naver-blog?limit=50
CollectionInspectionController (설정으로 활성화)
        ↓ 읽기 전용 트랜잭션
CollectionInspectionService
        ↓
collection_runs 최신 1건 + observations 최신 N건 + hair_styles
        ↓
최근 실행 수치, 제목·요약, 스타일, 작성일, 원문 링크 표시

브라우저 /h2-console
        ↓ 로컬 H2에 직접 연결
개발자가 collection_runs·observations SQL 조회
```

수집 확인 API는 개발 중 실제로 어떤 값이 저장됐는지 확인하기 위한 읽기 전용 경계입니다. 응답에는 API 키, 외부 ID, 내용 지문, 내부 실패 메시지를 포함하지 않으며 화면도 제목·요약을 사용자 리뷰나 전체 본문으로 표현하지 않습니다. `limit`은 1~100으로 제한합니다.

기본 로컬 프로필에서는 `COLLECTION_INSPECTION_ENABLED=true`와 H2 Console이 활성화됩니다. `/collections`는 직접 주소로 접근하며 전역 사용자 메뉴에는 노출하지 않습니다. `prod` 프로필은 수집 확인 API를 기본 `false`로 덮어쓰고 H2 Console을 비활성화합니다. 운영에서 조회 API를 명시적으로 켜면 별도 인증이 없는 개발용 응답이 공개될 수 있으므로 기본값을 유지합니다.

### 현재 데이터 모델

```text
data_sources (1) ─── (N) collection_runs
      │                       │
      └─────── (N) observations (N) ─── (1) hair_styles
                         │                    │
                         └ 수집 입력           └── (N) ranking_snapshots
```

| 테이블 | 역할 | 주요 제약 |
|---|---|---|
| `hair_styles` | 스타일 이름, slug, 카테고리, 길이, 설명, 관리 난이도, 톤, 태그 | `slug` 고유 |
| `data_sources` | 수집 출처의 키, 종류와 활성 상태 | `source_key` 고유 |
| `collection_runs` | 출처별 수집 구간, 상태, 처리 건수, 종료 시각과 안전한 오류 분류 | `data_source_id + run_key` 고유 |
| `observations` | 출처에서 관측한 스타일 언급, 선택적 원문 URL, 반응 수와 현재 입력 감정 값 | 출처별 `external_id`, 출처별 `fingerprint` 고유 |
| `ranking_snapshots` | 스타일별 기간·날짜의 순위, 점수, 산정 버전과 생성 시각 | 스타일·기간·날짜 및 기간·날짜·순위 각각 고유 |

`observations`는 출처, 수집 실행과 헤어스타일을 참조하고, `ranking_snapshots`는 헤어스타일을 참조합니다. 일간 생성은 관측이 없으면 기존 결과를 보존하고, 같은 날짜는 중복 없이 교체합니다. 가장 최근 이전 일간 스냅샷으로 `rankChange`를 계산하며 미래 날짜는 거부합니다. `scoring_version`, `created_at`, `snapshot_date`로 산정 규칙·생성 시각·서울 시간 집계일을 추적하고 API도 `scoringVersion`, `generatedAt`, `snapshotDate`를 반환합니다. Flyway V1은 핵심 테이블, V2는 수집 기반·산정 버전·순위 고유 제약, V3는 네이버 출처와 `observations.source_url`을 구성하며 JPA는 두 프로필에서 `validate`로 확인합니다.

현재 `hair_styles`에는 이미지 경로나 바이너리를 저장하지 않습니다. 화면 이미지는 `frontend/src/lib/style-images.ts`가 스타일 slug를 `frontend/public/images/hairstyles`의 파일 경로에 매핑합니다.

### 로컬과 운영 프로필

| 구분 | 기본 로컬 | `prod` |
|---|---|---|
| DB | 메모리 H2(PostgreSQL 호환 모드) | PostgreSQL |
| 접속 설정 | `application.yml`의 고정 로컬 값 | `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` |
| 데모 시드 | 항상 활성화 | `SEED_DEMO_DATA`, 기본 `false` |
| H2 Console | `/h2-console` 활성 | 비활성 |
| 수집 확인 API | 기본 활성 | `COLLECTION_INSPECTION_ENABLED`, 기본 `false` |
| 데이터 수명 | 서버 종료 시 소멸 | PostgreSQL 볼륨·서버 정책에 따라 유지 |
| Flyway/JPA | Flyway 사용, JPA validate | Flyway 사용, JPA validate |

현재 자동 테스트는 PostgreSQL 호환 모드 H2에서 중복·동시성까지 검증합니다. SQL과 트랜잭션 경계는 PostgreSQL에서도 같은 제약을 사용하지만 실제 PostgreSQL의 락 대기·교착 판정은 아직 자동 검증하지 않았으며 운영 전 Testcontainers 또는 CI PostgreSQL 검증이 필요합니다.

### CORS 경계

Spring Boot의 CORS 설정은 `/api/**`에만 적용되므로 활성화된 수집 확인 API도 같은 경계를 사용합니다. 허용 Origin은 `FRONTEND_ORIGIN` 한 개이며 기본값은 `http://localhost:3000`, 허용 메서드는 현재 `GET`입니다. Swagger UI, Actuator와 브라우저가 백엔드에 직접 여는 로컬 H2 Console은 이 API CORS 매핑 대상이 아닙니다.

### 아직 없는 구성

수집 실행용 공개 API, 자동 스케줄러, 헤어 키워드·동의어 정규화, AI 감정 분석, 주간·월간 관측 기반 생성, 출처 편향·스팸 보정과 “가장 최근 검증된 실제 랭킹” 유지 정책은 현재 코드에 없습니다. 네이버 블로그 관측 수집은 가능하지만 일간 랭킹 생성과 자동으로 이어지지 않으며, YouTube·X 등 다른 공식 API 어댑터도 아직 없습니다.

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
