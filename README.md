# 머랭 (머리랭킹)

미용실에 가기 전 어떤 헤어스타일을 선택할지 고민하는 사용자를 위한 기간별 헤어 트렌드 랭킹 서비스입니다.

> 기본 화면에 표시되는 랭킹은 외부 서비스에서 수집한 실시간 결과가 아닙니다. 로컬 Spring Boot는 데모 시드 랭킹을 제공하고, 랭킹 API가 실패하면 프런트엔드가 별도의 데모 데이터로 대체합니다. 네이버 블로그 관측을 수집해도 랭킹 자동 생성은 아직 실행하지 않습니다.

## 현재 구현 범위

### 사용자 화면

- 반응형 랜딩 페이지와 일간·주간·월간 랭킹 전환
- Spring Boot 랭킹 API 호출 및 4초 타임아웃·오류 시 프런트엔드 데모 데이터 대체
- 스타일 이름·태그 검색과 펌·커트·스타일링 카테고리, 숏·미디엄·롱 길이 필터의 조합
- 스타일 목록 API의 로딩, 오류, 검색 결과 없음과 재시도 상태
- `/styles/[slug]` 상세 페이지의 AI 이미지, 설명, 카테고리, 길이, 손질 난이도, 태그 표시
- 상세 API 로딩·오류·404 상태와 뒤로 가기·스타일 목록 이동
- 생성형 AI 헤어스타일 이미지, AI 이미지 표시와 참고용 안내
- 트렌드 점수를 0~5개, 0.5 단위로 환산한 머랭쿠키 표시와 머랭이 마스코트
- 전역 메뉴에는 노출하지 않고 `/collections`로 직접 접근해 최근 네이버 수집 실행 수치와 저장된 제목·요약·원문 링크를 확인하는 로컬 개발용 화면

스타일 목록은 `GET /api/styles`, 상세 페이지는 `GET /api/styles/{slug}`를 호출합니다. 스타일 데이터는 백엔드에서 조회하지만 이미지는 응답에 포함되지 않으며, 두 화면 모두 프런트엔드가 slug를 이미지 파일 경로에 매핑합니다.

### 백엔드와 데이터

- Spring Boot 기반 랭킹·스타일 조회 REST API
- `GET /api/styles`의 이름·태그 검색과 선택적 `category`, `lengthType` 결합 필터
- JPA와 Flyway를 통한 데이터 접근 및 스키마 관리
- H2 로컬 프로필과 PostgreSQL `prod` 프로필
- 로컬 시작 시 헤어스타일 5개와 일간·주간·월간 랭킹 스냅샷을 넣는 데모 시드
- Flyway V2의 수집 기반과 V3의 네이버 출처·원문 URL 저장 컬럼
- 실행 이력을 먼저 독립 커밋하고 관측 실패는 롤백한 뒤 `FAILED`를 별도 커밋하는 수집 트랜잭션 경계
- 수집 기간·공백·DB 길이·null·음수·스타일 존재 여부를 저장 전에 검사하는 안전한 입력 검증
- 실행 키·외부 ID·정규화 내용 지문과 DB 고유 제약을 이용한 순차·동시 중복 방지
- 네이버 API HUB의 블로그 검색 API를 날짜순으로 호출하고 등록된 스타일별 당일 문서를 관측으로 저장하는 실제 수집기
- 네이버 결과의 HTML 표시 태그 정리, 서울 날짜 필터, 원문 링크 보존과 스타일 slug·링크 SHA-256 외부 ID 생성
- 최근 수집 실행과 최신 관측 최대 100건을 반환하되 API 키·외부 ID·지문·내부 오류를 노출하지 않는 읽기 전용 조회 API
- 기본 H2 프로필의 H2 Console과 수집 조회 API 활성화, `prod` 프로필의 두 개발용 기능 기본 비활성화
- 테스트용 수집기 입력을 서울 시간 일간 랭킹으로 생성하며 미래 날짜·빈 입력·재생성을 검증하는 서비스
- `scoringVersion`, 생성 시각과 기준일을 저장하고 랭킹 API로 제공하는 산정 이력

네이버 블로그 수집기는 기본적으로 꺼져 있고 환경 변수로 허용한 서버 시작 시 한 번 실행됩니다. 공개 실행 API와 자동 스케줄러는 없습니다. 블로그 검색 API가 반응 수와 감정 값을 제공하지 않으므로 `engagementCount=0`, `sentiment=UNKNOWN`으로 저장하며 이를 좋아요·조회수나 AI 분석 결과로 표현하지 않습니다. 같은 `runKey`는 상태와 관계없이 재사용하고, 실패 실행을 다시 시도하려면 새 `runKey`를 사용합니다. 오류 이력에는 API 키, 원문 전체나 입력 식별자 값을 저장하지 않습니다. 트랜잭션·검증·점수 규칙은 [랭킹 산정 규칙](docs/RANKING_MODEL.md)에 정리되어 있습니다.

랭킹 응답의 `isDemo=false`는 “프런트엔드 장애 대체 데이터가 아니다”라는 뜻일 뿐 실시간 데이터라는 의미가 아닙니다. 로컬 H2에서 받은 응답도 `DemoDataInitializer`가 넣은 데모 시드일 수 있습니다.

## 향후 구현 예정

- YouTube·X 등 추가로 사용 허가를 받은 공식 API 연동
- 네이버를 포함한 공식 API 데이터의 헤어 키워드·동의어 정규화와 스타일 매칭 검수
- AI 감정 분석과 자동 수집·정기 배치
- 주간·월간 실제 지표 랭킹 생성과 출처 편향·스팸 보정
- 외부 API 장애 시 최근 실제 랭킹을 유지하는 정책
- 오래 남은 `RUNNING` 실행 복구와 운영 알림
- 관리자 검수 화면과 배포 자동화

위 항목은 목표 설계이며 현재 구현 범위가 아닙니다. 화면의 데이터 산정 설명 문구도 이 목표를 설명하는 콘텐츠로, 실제 수집 파이프라인과 아직 연결되어 있지 않습니다.

## 기술 구성과 요구 버전

| 구분 | 기술 또는 요구사항 |
|---|---|
| Frontend | Next.js 16, React 19, TypeScript, Tailwind CSS |
| 패키지 도구 | pnpm 11.19.0 |
| Node.js | 20.19.0 이상 |
| Backend | Java 21, Spring Boot 3.5, Spring Data JPA, Flyway |
| Database | H2(local), PostgreSQL(production) |
| Frontend test | Vitest, React Testing Library, jsdom |
| Backend test | JUnit 5, MockMvc |

Gradle은 저장소의 Wrapper를 사용하므로 별도로 설치하지 않아도 됩니다. 백엔드 전용 린트 작업은 아직 구성되어 있지 않습니다.

## 프로젝트 구조

```text
hair-rank/
├─ frontend/
│  ├─ src/
│  │  ├─ app/          # 랜딩, styles/[slug] 상세, collections 수집 확인 경로와 상태 화면
│  │  ├─ components/   # 목록·랭킹·상세 UI 컴포넌트와 상호작용 테스트
│  │  └─ lib/          # API 호출, 타입, 데모 데이터, slug 이미지 매핑
│  ├─ public/          # 생성형 AI 이미지와 정적 이미지
│  ├─ vitest.config.mts # Vitest와 jsdom 테스트 설정
│  └─ package.json     # pnpm 실행 명령과 프런트엔드 의존성
├─ backend/
│  ├─ src/main/java/com/meorang/api/
│  │  ├─ collection/   # 출처·실행·관측, 실패 이력, 검증과 동시 중복 방지
│  │  ├─ common/       # 공통 오류 응답과 예외 처리
│  │  ├─ config/       # CORS와 데모 시드 설정
│  │  ├─ ranking/      # 랭킹 조회와 일간 스냅샷 생성
│  │  └─ style/        # 스타일 Controller, Service, Repository, Domain, DTO
│  ├─ src/main/resources/
│  │  ├─ application.yml       # H2 기반 기본 프로필
│  │  ├─ application-prod.yml  # PostgreSQL prod 프로필
│  │  └─ db/migration/         # V1 핵심·V2 수집 기반·V3 네이버 수집 Flyway 변경
│  └─ src/test/        # 랭킹·스타일 API와 수집·생성 통합 테스트
├─ .github/workflows/  # PR과 main push에서 백엔드·프런트엔드를 검증하는 CI
├─ docs/               # 아키텍처, ADR, 랭킹 공식과 이미지 제작 기록
├─ .env.example        # 전체 환경 변수 참고 목록
└─ docker-compose.yml  # PostgreSQL 한 개만 실행
```

이미지 제작 기준과 파일 목록은 [생성형 AI 헤어 이미지 가이드](docs/AI_IMAGES.md), 산정 공식은 [랭킹 산정 규칙](docs/RANKING_MODEL.md), 현재와 목표 구조는 [아키텍처 문서](docs/ARCHITECTURE.md), 기술 선택 근거는 [기술 결정 기록](docs/DECISIONS.md)에서 확인할 수 있습니다.

## API

백엔드 기본 주소는 `http://localhost:8080`입니다.

| 방법 | 경로 | 현재 동작 |
|---|---|---|
| GET | `/api/rankings` | 최신 랭킹 조회. `period`는 `daily`, `weekly`, `monthly`이며 생략하면 `daily`. 응답에 `snapshotDate`, `scoringVersion`, `generatedAt` 포함 |
| GET | `/api/styles` | 스타일 목록 조회. `query` 이름·태그 검색과 `category=펌|커트|스타일링`, `lengthType=숏|미디엄|롱` 필터를 선택적으로 조합 |
| GET | `/api/styles/{slug}` | slug로 스타일 상세 조회. Next.js `/styles/[slug]` 화면이 호출하며 없는 slug는 404 |
| GET | `/api/collections/naver-blog?limit=50` | 로컬 개발용 네이버 수집 현황 조회. 최근 실행과 최신 관측을 반환하며 `limit`은 1~100. `prod` 기본 비활성 |
| GET | `/swagger-ui.html` | Swagger UI |
| GET | `/actuator/health` | 애플리케이션 상태 확인 |

랭킹 데이터가 없으면 랭킹 API는 404를 반환합니다. 지원하지 않는 기간은 400, 존재하지 않는 스타일 slug는 404를 반환합니다. 관측 기반 일간 생성은 `DAILY_V1`, 백엔드 데모 시드는 `DEMO_SEED_V1`, 프런트엔드 장애 대체는 `FRONTEND_DEMO_V1`로 구분합니다.

## 설치와 실행

### 1. 프런트엔드

Node.js와 pnpm 버전을 먼저 확인합니다.

```powershell
node --version
pnpm --version
cd C:\hair-rank\frontend
pnpm install
```

pnpm이 없다면 Node.js의 Corepack을 활성화한 뒤 프로젝트 버전에 맞춥니다.

```powershell
corepack enable
corepack prepare pnpm@11.19.0 --activate
```

개발 서버는 다음과 같이 실행합니다.

```powershell
cd C:\hair-rank\frontend
Copy-Item .env.example .env.local
pnpm dev
```

브라우저에서 `http://localhost:3000`을 엽니다. 테스트, 린트, 빌드, 빌드 결과 실행 명령은 다음과 같습니다.

```powershell
pnpm test
pnpm lint
pnpm build
pnpm start
```

개발 중 테스트를 감시 모드로 실행하려면 `pnpm test:watch`를 사용합니다.

### 2. 백엔드: 기본 H2 프로필

Java 21을 확인하고 별도의 DB 설치 없이 실행합니다.

```powershell
java -version
cd C:\hair-rank\backend
.\gradlew.bat bootRun
```

기본 프로필은 메모리 H2를 사용합니다. 시작할 때 데모 시드를 넣고, 서버를 종료하면 데이터가 사라집니다.

수집 데이터를 눈으로 확인하는 방법은 두 가지입니다. 두 방법 모두 이 기능이 추가된 코드로 백엔드를 다시 실행한 뒤 사용합니다.

1. 프런트엔드 개발 서버도 실행하고 [http://localhost:3000/collections](http://localhost:3000/collections)을 엽니다. 최근 수집 실행 수치와 최신 관측 50건의 제목·요약·원문 링크를 볼 수 있습니다.
2. [http://localhost:8080/h2-console](http://localhost:8080/h2-console)에서 DB를 직접 조회합니다.

H2 로그인 화면에는 다음 값을 입력합니다.

| 항목 | 값 |
|---|---|
| JDBC URL | `jdbc:h2:mem:meorang;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH` |
| User Name | `sa` |
| Password | 비워 둠 |

연결한 뒤 아래 SQL을 실행하면 최신 수집 데이터와 스타일 이름을 함께 볼 수 있습니다.

```sql
SELECT
    o.id,
    hs.name AS style_name,
    o.observed_at,
    o.content_text,
    o.source_url
FROM observations o
JOIN hair_styles hs ON hs.id = o.hair_style_id
ORDER BY o.id DESC;
```

H2는 메모리 DB이므로 백엔드를 재시작하면 이전 관측도 사라집니다. 네이버 환경 변수와 `NAVER_BLOG_COLLECT_ON_STARTUP=true`를 설정해 다시 시작하면 새 H2에 다시 수집됩니다. `prod` 프로필에서는 H2 Console과 수집 확인 API가 기본적으로 꺼집니다.

테스트와 빌드는 다음과 같습니다.

```powershell
.\gradlew.bat test
.\gradlew.bat build
```

`build`에는 테스트가 포함됩니다. 백엔드 전용 린트 작업은 현재 Gradle에 구성되어 있지 않습니다.

### 자동 검증

GitHub Actions의 `.github/workflows/ci.yml`은 `main` 대상 PR과 `main` push에서 Java 21 백엔드 테스트, Node.js 24·pnpm 11.19.0 프런트엔드 테스트·lint·production build를 실행합니다. 실제 API 키 없이 모의 응답과 로컬 데이터베이스로 검증합니다.

### 2-1. 네이버 블로그 실제 수집 실행

네이버 API HUB Application에서 **블로그 검색 API**를 선택해 발급한 Client ID와 Client Secret을 사용합니다. 이 프로젝트는 새 API HUB 주소와 헤더를 사용하므로 예전 `openapi.naver.com`용 키와 혼용하지 않습니다.

이미 백엔드가 실행 중이면 해당 창에서 `Ctrl+C`로 중지합니다. 같은 PowerShell 창에서 키와 실행 스위치를 설정하고 다시 시작합니다.

```powershell
$env:NAVER_CLIENT_ID = "발급받은 실제 Client ID"
$env:NAVER_CLIENT_SECRET = "발급받은 실제 Client Secret"
$env:NAVER_BLOG_COLLECT_ON_STARTUP = "true"

cd C:\hair-rank\backend
.\gradlew.bat bootRun
```

기본 동작은 다음과 같습니다.

- 서울 시간의 오늘 하루를 대상으로 등록된 헤어스타일 이름별 블로그 검색을 실행합니다.
- 스타일당 최대 100개, 1페이지만 요청하므로 현재 데모 스타일 5개 기준 최대 5회 API를 호출합니다.
- 같은 날짜의 기본 실행 키는 `naver-blog:YYYY-MM-DD`입니다. 같은 H2 실행 중 다시 요청하면 수집기를 호출하지 않고 기존 실행을 재사용합니다.
- 실패 이력을 보존한 채 다시 시도하려면 새 실행 키를 지정합니다.

```powershell
$env:NAVER_BLOG_RUN_KEY = "naver-blog:2026-08-21:retry-1"
.\gradlew.bat bootRun
```

성공하면 로그에 `네이버 블로그 일간 수집 완료`와 fetched/inserted 건수가 표시됩니다. 기본 H2는 서버 종료 시 관측 데이터도 사라집니다. 관측 수집 후 `DAILY_V1` 랭킹을 자동 생성하는 스케줄러나 실행 API는 아직 없으므로 화면의 데모 랭킹이 즉시 바뀌지는 않습니다.

호출량은 다음 변수로 조정할 수 있지만 API HUB의 현재 한도와 요금 정책을 먼저 확인합니다.

```powershell
$env:NAVER_BLOG_DISPLAY = "100"              # 요청당 1~100개
$env:NAVER_BLOG_CONNECT_TIMEOUT = "3s"        # API 연결 제한 시간
$env:NAVER_BLOG_READ_TIMEOUT = "10s"          # API 응답 제한 시간
$env:NAVER_BLOG_MAX_PAGES_PER_STYLE = "1"    # 스타일당 1~10페이지
```

Client Secret은 README, `.env.example`, Git 커밋이나 화면 캡처에 실제 값으로 적지 않습니다.

### 3. 백엔드: PostgreSQL prod 프로필

[docker-compose.yml](docker-compose.yml)은 애플리케이션이 아니라 PostgreSQL 한 개만 실행합니다.

```powershell
cd C:\hair-rank
docker compose up -d postgres
docker compose ps
```

같은 PowerShell 창에서 Spring Boot 환경 변수를 설정한 뒤 실행합니다.

```powershell
$env:SPRING_PROFILES_ACTIVE = "prod"
$env:DB_URL = "jdbc:postgresql://localhost:5432/meorang"
$env:DB_USERNAME = "meorang"
$env:DB_PASSWORD = "meorang-local"
$env:FRONTEND_ORIGIN = "http://localhost:3000"
$env:SEED_DEMO_DATA = "false"

cd C:\hair-rank\backend
.\gradlew.bat bootRun
```

`SEED_DEMO_DATA=false`인 새 DB에는 랭킹이 없어 랭킹 API가 404를 반환할 수 있습니다. 포트폴리오 시연용 시드를 넣으려면 값을 `true`로 바꿉니다. 운영 시 기본값은 `false`입니다.

`prod`에서 개발용 수집 확인 API까지 의도적으로 열어야 할 때만 `COLLECTION_INSPECTION_ENABLED=true`를 추가합니다. API가 인증 없이 관측 제목·요약을 반환하므로 공개 운영 서버에서는 기본값 `false`를 유지합니다. H2 Console은 `prod`에서 항상 비활성입니다.

PostgreSQL만 중지하려면 저장소 루트에서 다음 명령을 사용합니다.

```powershell
docker compose down
```

## 환경 변수

루트의 [.env.example](.env.example)은 전체 변수의 **참고 목록**이며 Next.js나 Spring Boot가 자동으로 읽지 않습니다.

- Next.js 변수는 [frontend/.env.example](frontend/.env.example)을 `frontend/.env.local`로 복사한 뒤 개발 서버를 다시 시작해야 적용됩니다.
- Spring Boot 변수는 실행할 PowerShell 창에 `$env:변수명 = "값"`으로 설정하거나 IDE 실행 설정에 등록합니다.
- `docker-compose.yml`의 DB 이름·사용자·비밀번호는 각각 `meorang`, `meorang`, `meorang-local`이며 [.env.example](.env.example)과 일치합니다.

| 변수 | 현재 사용 여부 | 역할과 적용 위치 |
|---|---|---|
| `NEXT_PUBLIC_API_BASE_URL` | 사용 | 프런트엔드가 호출할 백엔드 주소. `frontend/.env.local`에 설정 |
| `DB_URL` | prod에서 사용 | Spring Boot PostgreSQL JDBC 주소 |
| `DB_USERNAME` | prod에서 사용 | PostgreSQL 사용자 |
| `DB_PASSWORD` | prod에서 사용 | PostgreSQL 비밀번호 |
| `FRONTEND_ORIGIN` | 사용 | `/api/**` CORS에서 허용할 프런트엔드 Origin. 미설정 시 `http://localhost:3000` |
| `COLLECTION_INSPECTION_ENABLED` | 로컬 기본 사용·prod 선택 사용 | 읽기 전용 `/api/collections/**` 개발 조회 기능. 로컬 기본 `true`, prod 기본 `false` |
| `SPRING_PROFILES_ACTIVE` | prod 실행 시 사용 | `prod` 설정 활성화 |
| `SEED_DEMO_DATA` | prod에서 사용 | prod 프로필의 데모 시드 여부. 기본 `false`; 로컬 H2는 설정과 무관하게 시드 활성화 |
| `NAVER_CLIENT_ID` | 네이버 수집 시 사용 | API HUB Application의 Client ID. 서버 시작 전 PowerShell 또는 IDE에 설정 |
| `NAVER_CLIENT_SECRET` | 네이버 수집 시 사용 | API HUB Application의 Client Secret. 로그·파일·Git에 저장하지 않음 |
| `NAVER_BLOG_COLLECT_ON_STARTUP` | 선택 사용 | `true`일 때 서버 시작 시 오늘 블로그를 1회 수집. 기본 `false` |
| `NAVER_BLOG_DISPLAY` | 선택 사용 | 네이버 요청당 결과 수. 1~100, 기본 100 |
| `NAVER_BLOG_MAX_PAGES_PER_STYLE` | 선택 사용 | 스타일별 최대 페이지 수. 1~10, 기본 1 |
| `NAVER_BLOG_RUN_KEY` | 재시도 시 선택 사용 | 비어 있으면 `naver-blog:YYYY-MM-DD`. 실패 후 재시도는 새 값 사용 |
| `NAVER_BLOG_CONNECT_TIMEOUT` | 선택 사용 | 네이버 API 연결 제한 시간. 0초보다 큰 Spring Duration, 기본 `3s` |
| `NAVER_BLOG_READ_TIMEOUT` | 선택 사용 | 네이버 API 응답 제한 시간. 0초보다 큰 Spring Duration, 기본 `10s` |
| `NAVER_API_BASE_URL` | 테스트·게이트웨이에서 선택 사용 | 기본 `https://naverapihub.apigw.ntruss.com`; 일반 실행에서는 변경하지 않음 |
| `OPENAI_API_KEY` | 향후 사용 예정 | 감정 분석 등 AI API 연동용. 현재 코드에서 읽지 않음 |
| `X_API_BEARER_TOKEN` | 향후 사용 예정 | X 공식 API 연동용. 현재 코드에서 읽지 않음 |

실제 비밀번호와 API 키가 든 `.env`, `.env.local` 파일은 커밋하지 않습니다.

## Git 작업 원칙

1. 기능마다 `feature/...` 브랜치를 만듭니다.
2. 변경 전후에 `git status`와 `git diff`를 확인합니다.
3. 기능·수정·문서 단위로 작은 커밋을 남깁니다.
4. `.env`와 API 키는 절대로 커밋하지 않습니다.
