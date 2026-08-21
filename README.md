# 머랭 (머리랭킹)

미용실에 가기 전 어떤 헤어스타일을 선택할지 고민하는 사용자를 위한 기간별 헤어 트렌드 랭킹 서비스입니다.

> 현재 화면에 표시되는 랭킹은 외부 서비스에서 수집한 실시간 결과가 아닙니다. 로컬 Spring Boot는 데모 시드 데이터를 제공하고, 랭킹 API가 실패하면 프런트엔드가 별도의 데모 데이터로 대체합니다.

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

스타일 목록은 `GET /api/styles`, 상세 페이지는 `GET /api/styles/{slug}`를 호출합니다. 스타일 데이터는 백엔드에서 조회하지만 이미지는 응답에 포함되지 않으며, 두 화면 모두 프런트엔드가 slug를 이미지 파일 경로에 매핑합니다.

### 백엔드와 데이터

- Spring Boot 기반 랭킹·스타일 조회 REST API
- `GET /api/styles`의 이름·태그 검색과 선택적 `category`, `lengthType` 결합 필터
- JPA와 Flyway를 통한 데이터 접근 및 스키마 관리
- H2 로컬 프로필과 PostgreSQL `prod` 프로필
- 로컬 시작 시 헤어스타일 5개와 일간·주간·월간 랭킹 스냅샷을 넣는 데모 시드
- Flyway V2의 데이터 출처·수집 실행·관측 데이터 스키마와 JPA 도메인
- 실행 이력을 먼저 독립 커밋하고 관측 실패는 롤백한 뒤 `FAILED`를 별도 커밋하는 수집 트랜잭션 경계
- 수집 기간·공백·DB 길이·null·음수·스타일 존재 여부를 저장 전에 검사하는 안전한 입력 검증
- 실행 키·외부 ID·정규화 내용 지문과 DB 고유 제약을 이용한 순차·동시 중복 방지
- 테스트용 수집기 입력을 서울 시간 일간 랭킹으로 생성하며 미래 날짜·빈 입력·재생성을 검증하는 서비스
- `scoringVersion`, 생성 시각과 기준일을 저장하고 랭킹 API로 제공하는 산정 이력

수집 기반은 테스트로 실행할 수 있지만 실제 외부 API 어댑터, 실행 API와 스케줄러는 없습니다. 관측 입력의 감정 값도 AI가 계산한 결과가 아니라 테스트 fixture가 제공합니다. 같은 `runKey`는 상태와 관계없이 재사용하고, 실패 실행을 다시 시도하려면 새 `runKey`를 사용합니다. 오류 이력에는 API 키, 원문 전체나 입력 식별자 값을 저장하지 않습니다. 트랜잭션·검증·점수 규칙은 [랭킹 산정 규칙](docs/RANKING_MODEL.md)에 정리되어 있습니다.

랭킹 응답의 `isDemo=false`는 “프런트엔드 장애 대체 데이터가 아니다”라는 뜻일 뿐 실시간 데이터라는 의미가 아닙니다. 로컬 H2에서 받은 응답도 `DemoDataInitializer`가 넣은 데모 시드일 수 있습니다.

## 향후 구현 예정

- 네이버·YouTube·X 등 사용 허가를 받은 공식 API 연동
- 공식 API 데이터의 헤어 키워드·동의어 정규화와 스타일 매칭 검수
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
│  │  ├─ app/          # 랜딩과 styles/[slug] 동적 상세 경로, 상태 화면, 전역 스타일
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
│  │  └─ db/migration/         # V1 핵심·V2 수집 기반 Flyway 변경
│  └─ src/test/        # 랭킹·스타일 API와 수집·생성 통합 테스트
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

테스트와 빌드는 다음과 같습니다.

```powershell
.\gradlew.bat test
.\gradlew.bat build
```

`build`에는 테스트가 포함됩니다. 백엔드 전용 린트 작업은 현재 Gradle에 구성되어 있지 않습니다.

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
| `SPRING_PROFILES_ACTIVE` | prod 실행 시 사용 | `prod` 설정 활성화 |
| `SEED_DEMO_DATA` | prod에서 사용 | prod 프로필의 데모 시드 여부. 기본 `false`; 로컬 H2는 설정과 무관하게 시드 활성화 |
| `NAVER_CLIENT_ID` | 향후 사용 예정 | 네이버 공식 API 연동용. 현재 코드에서 읽지 않음 |
| `NAVER_CLIENT_SECRET` | 향후 사용 예정 | 네이버 공식 API 연동용. 현재 코드에서 읽지 않음 |
| `OPENAI_API_KEY` | 향후 사용 예정 | 감정 분석 등 AI API 연동용. 현재 코드에서 읽지 않음 |
| `X_API_BEARER_TOKEN` | 향후 사용 예정 | X 공식 API 연동용. 현재 코드에서 읽지 않음 |

실제 비밀번호와 API 키가 든 `.env`, `.env.local` 파일은 커밋하지 않습니다.

## Git 작업 원칙

1. 기능마다 `feature/...` 브랜치를 만듭니다.
2. 변경 전후에 `git status`와 `git diff`를 확인합니다.
3. 기능·수정·문서 단위로 작은 커밋을 남깁니다.
4. `.env`와 API 키는 절대로 커밋하지 않습니다.
