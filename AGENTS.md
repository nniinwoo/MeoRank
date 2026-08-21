# AGENTS.md

이 파일은 `C:\hair-rank` 전체에 적용되는 작업 지침입니다. 더 안쪽의 `AGENTS.md`가 있으면 해당 폴더에서는 그 지침도 함께 따릅니다.

## 프로젝트 구조

- `frontend/`: Next.js 사용자 화면
  - `src/app/`: 페이지, 레이아웃, 전역 스타일
  - `src/components/`: 화면 컴포넌트와 상호작용 테스트
  - `src/lib/`: API 호출, 타입, 데모 데이터와 slug 이미지 매핑
  - `public/`: 정적·생성형 AI 이미지
- `backend/`: 하나의 Spring Boot 백엔드 애플리케이션
  - `collection/`: 데이터 출처·수집 실행·관측 도메인, 수집 계약과 중복 방지
  - `common/`: 공통 오류 처리
  - `config/`: CORS와 데모 시드
  - `ranking/`, `style/`: 랭킹 생성·조회와 스타일 조회 기능
  - `src/main/resources/`: 프로필 설정과 Flyway
  - `src/test/`: 통합 테스트
- `docs/`: 아키텍처, 기술 결정, 이미지 기록
- `docker-compose.yml`: PostgreSQL만 실행

## 작업 범위

- 프런트엔드 작업은 기본적으로 `frontend/`에 한정하고 API 계약 변경이 필요하면 백엔드와 문서를 함께 확인합니다.
- 백엔드 작업은 기본적으로 `backend/`에 한정하고 응답 형식 변경이 프런트엔드에 미치는 영향을 확인합니다.
- `frontend/AGENTS.md`의 Next.js 자동 생성 블록은 수정하거나 제거하지 않습니다.
- 사용자가 만든 기존 변경을 덮어쓰거나 되돌리지 않습니다.

## 실행과 검증

### Frontend

```powershell
cd C:\hair-rank\frontend
pnpm install
pnpm dev
pnpm test
pnpm lint
pnpm build
```

프런트엔드 컴포넌트 테스트는 Vitest와 React Testing Library를 사용합니다. 반복 실행은 `pnpm test`, 감시 모드는 `pnpm test:watch`입니다.

### Backend

```powershell
cd C:\hair-rank\backend
.\gradlew.bat bootRun
.\gradlew.bat test
.\gradlew.bat build
```

현재 백엔드 전용 린트 작업은 없습니다. PostgreSQL이 필요하면 저장소 루트에서 `docker compose up -d postgres`를 먼저 실행합니다.

## 문서와 구현 동기화

다음 변경에는 README와 관련 문서를 함께 갱신합니다.

- 실행 명령, 요구 버전, 환경 변수 또는 프로필 변경
- API 경로, 쿼리, 응답, 오류 상태 변경
- 프로젝트 폴더 구조나 데이터 모델 변경
- 데모 대체 동작과 실제 데이터 처리 흐름 변경
- 기술 선택이나 아키텍처 경계 변경
- 수집 실패·재시도 정책, 랭킹 산정 버전 또는 생성 이력 변경

현재 구현은 `README.md`의 “현재 구현 범위”와 `docs/ARCHITECTURE.md`의 “As-Is”에, 아직 만들지 않은 내용은 “향후 구현 예정”과 “To-Be”에 기록합니다.

## 데이터 표현 규칙

- H2 시작 시 `DemoDataInitializer`가 넣는 행은 **백엔드 데모 시드 데이터**입니다.
- API 장애 시 `frontend/src/lib/mock-data.ts`가 제공하는 값은 **프런트엔드 데모 대체 데이터**입니다.
- 두 데이터를 외부 API에서 수집한 실제 랭킹 또는 실시간 트렌드라고 표현하지 않습니다.
- 랭킹 응답의 `isDemo=false`는 백엔드 응답이라는 뜻이며 실시간·실제 데이터임을 보장하지 않습니다.
- 머랭쿠키 개수는 사용자 리뷰 평점이 아니라 트렌드 점수를 5개 기준으로 환산한 표시입니다.
- 외부 수집, 감정 분석, 배치와 최근 실제 랭킹 유지 정책은 구현되기 전까지 목표 설계로 표시합니다.
- 테스트 수집기로 저장한 관측과 생성한 스냅샷은 **수집 기반 테스트 데이터**이며 외부 API 실제 데이터로 표현하지 않습니다.
- 랭킹 공식이나 중복 경계를 바꾸면 `docs/RANKING_MODEL.md`, ADR, 마이그레이션과 회귀 테스트를 함께 확인합니다.
- 수집 실행 시작·실패 기록과 관측 저장은 별도 Spring 빈의 명시적 트랜잭션 경계를 유지합니다. 같은 클래스 내부 호출로 `REQUIRES_NEW`를 우회하지 않습니다.
- 실패한 수집 `runKey`는 감사 이력으로 재사용하며 재시도는 새 `runKey`를 사용합니다.
- 실패 메시지에는 예외 원문, API 키, 관측 원문 전체, 외부 식별자나 개인정보 값을 넣지 않습니다.
- H2 동시성 테스트만으로 PostgreSQL 락·교착 동작까지 같다고 단정하지 않습니다.

## 환경 변수와 비밀정보

- 실제 값이 든 `.env`, `.env.local`, API 키, 토큰과 운영 비밀번호를 커밋하지 않습니다.
- 공유 가능한 변수 이름과 로컬 예시만 `.env.example`에 기록합니다.
- 새 환경 변수를 코드에 추가하면 사용 프로필, 설정 위치, 기본값과 현재 사용 여부를 README에도 기록합니다.
- 로그, 테스트 fixture, 문서와 스크린샷에도 비밀정보를 넣지 않습니다.

## Flyway 변경 규칙

- 이미 공유되거나 영속 DB에 적용된 마이그레이션 파일은 수정하지 않고 다음 버전을 추가합니다.
- 적용 여부가 불명확하면 Git 이력, 원격·배포 설정과 영속 DB의 flyway_schema_history를 먼저 확인합니다.
- 이번 수집 기반 V2는 최초 커밋 전 미추적 상태이고 영속 적용 단서가 없어 V2 안에서 정리했습니다. 외부 적용 사실이 확인되면 V2를 원본으로 복구하고 V3로 분리합니다.
