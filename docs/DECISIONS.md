# 기술 결정 기록

ADR(Architecture Decision Record)은 기술을 선택한 이유와 나중에 다시 검토할 조건을 남기는 문서입니다.

## ADR-001: 백엔드는 Java와 Spring Boot를 사용한다

- **날짜:** 2026-08-21
- **상태:** 채택
- **배경:** 프로젝트 소유자의 자바·스프링 백엔드 취업 목표와 일치하는 실전형 포트폴리오가 필요하다.
- **결정:** Java 21과 Spring Boot 3.5를 사용해 REST API, 데이터 접근, 예외 처리와 설정을 구현한다.
- **검토한 대안:** Node.js/NestJS, Python/FastAPI, Kotlin/Spring Boot.
- **장점:** 취업 목표와 직접 연결되고 Spring Data JPA, 트랜잭션, 테스트와 향후 배치를 한 생태계에서 설명할 수 있다.
- **단점 및 위험:** 첫 프로젝트 기준으로 설정과 계층 구조의 학습량이 크며, 작은 기능에도 코드가 많아질 수 있다.
- **재검토 조건:** 목표 직무가 바뀌거나 Java 런타임 비용이 초기 운영 환경에서 감당하기 어려울 때.
- **관련 문서 또는 코드:** [backend/build.gradle](../backend/build.gradle), [MeorangApplication.java](../backend/src/main/java/com/meorang/api/MeorangApplication.java)

## ADR-002: 초기에는 모놀리식 Spring Boot 백엔드를 사용한다

- **날짜:** 2026-08-21
- **상태:** 채택
- **배경:** 첫 개인 프로젝트를 완주하면서 랭킹과 스타일 데이터 흐름을 한 곳에서 추적할 필요가 있다.
- **결정:** 랭킹, 스타일, 공통 오류 처리와 설정을 하나의 Spring Boot 애플리케이션으로 운영한다. 여기서 “모놀리식”은 **Spring Boot 백엔드**를 뜻하며 Next.js 프런트엔드와 백엔드를 하나의 실행 파일로 합친다는 의미가 아니다.
- **검토한 대안:** 수집·분석·조회 마이크로서비스 분리, 서버리스 함수 중심 구성.
- **장점:** 배포와 디버깅이 단순하고 트랜잭션 및 코드 탐색이 쉽다.
- **단점 및 위험:** 수집이나 AI 분석처럼 부하 특성이 다른 작업이 추가되면 함께 확장해야 하고 장애 영향 범위가 커질 수 있다.
- **재검토 조건:** 수집·분석 작업의 부하나 배포 주기가 조회 API와 명확히 달라지고 독립 확장이 필요할 때.
- **관련 문서 또는 코드:** [아키텍처 문서](ARCHITECTURE.md), [백엔드 시작점](../backend/src/main/java/com/meorang/api/MeorangApplication.java)

## ADR-003: 로컬 DB는 H2, 운영 DB는 PostgreSQL을 사용한다

- **날짜:** 2026-08-21
- **상태:** 채택
- **배경:** 처음 실행은 간단해야 하지만 운영에서는 영속 데이터, 관계와 날짜별 집계를 안정적으로 다뤄야 한다.
- **결정:** 기본 프로필은 PostgreSQL 호환 모드의 메모리 H2, `prod` 프로필은 PostgreSQL을 사용한다.
- **검토한 대안:** 모든 환경에서 PostgreSQL, SQLite, MySQL.
- **장점:** 로컬 준비가 빠르고 운영에서는 PostgreSQL의 관계형 기능과 생태계를 사용할 수 있다.
- **단점 및 위험:** H2와 PostgreSQL의 SQL·타입·동작 차이로 로컬에서 발견되지 않은 문제가 운영에서 생길 수 있다.
- **재검토 조건:** DB 차이로 인한 오류가 반복되거나 Docker 기반 PostgreSQL 로컬 실행이 팀의 기본 흐름이 될 때.
- **관련 문서 또는 코드:** [application.yml](../backend/src/main/resources/application.yml), [application-prod.yml](../backend/src/main/resources/application-prod.yml), [docker-compose.yml](../docker-compose.yml)

## ADR-004: 프런트엔드는 Next.js와 pnpm을 사용한다

- **날짜:** 2026-08-21
- **상태:** 채택
- **배경:** 반응형 포트폴리오 화면을 TypeScript로 만들고 의존성 설치 결과와 사용자 상호작용 테스트를 재현해야 한다.
- **결정:** Next.js 16과 React 19를 사용하고 패키지 도구는 `pnpm@11.19.0`으로 고정한다. 클라이언트 컴포넌트 테스트는 Vitest, React Testing Library와 jsdom을 사용한다. 전체 개발 도구 요구사항에 맞춰 Node.js 20.19.0 이상을 사용한다.
- **검토한 대안:** Vite와 React, npm, Yarn, Jest, 브라우저 E2E 테스트만 사용.
- **장점:** 라우팅과 빌드 구성이 통합되어 있고 pnpm 잠금 파일로 설치를 재현할 수 있다. Vitest와 Testing Library로 검색·필터 같은 사용자 동작을 빠르게 검증할 수 있다.
- **단점 및 위험:** Next.js의 서버·클라이언트 경계를 학습해야 하며 jsdom 테스트만으로 실제 브라우저 레이아웃 문제를 모두 발견할 수 없다.
- **재검토 조건:** async Server Component 테스트가 필요하거나 실제 브라우저 회귀가 늘어 Playwright 같은 E2E 도구가 필요할 때.
- **관련 문서 또는 코드:** [frontend/package.json](../frontend/package.json), [vitest.config.mts](../frontend/vitest.config.mts), [StyleCatalog 테스트](../frontend/src/components/style-catalog.test.tsx), [pnpm-lock.yaml](../frontend/pnpm-lock.yaml)

## ADR-005: 랭킹 API 장애 시 프런트엔드 데모 데이터로 대체한다

- **날짜:** 2026-08-21
- **상태:** 채택
- **배경:** 로컬 백엔드가 꺼져 있거나 포트폴리오 시연 중 API가 실패해도 화면 구조를 확인할 수 있어야 한다.
- **결정:** 랭킹 요청이 비정상 HTTP, 네트워크 오류 또는 4초 타임아웃으로 실패하면 프런트엔드의 기간별 데모 데이터를 반환하고 `isDemo=true`로 표시한다.
- **검토한 대안:** 오류 화면만 표시, 빈 목록 표시, 브라우저 캐시의 마지막 성공 응답 사용.
- **장점:** 백엔드 상태와 관계없이 UI 시연이 가능하고 장애 상태를 데모 표시로 구분할 수 있다.
- **단점 및 위험:** 사용자가 데모를 실제 랭킹으로 오해하거나 백엔드 장애 발견이 늦어질 수 있다.
- **재검토 조건:** 실제 사용자가 생기거나 최근 성공 응답 캐시·서버의 최근 실제 랭킹 유지 정책이 구현될 때.
- **관련 문서 또는 코드:** [api.ts](../frontend/src/lib/api.ts), [mock-data.ts](../frontend/src/lib/mock-data.ts), [아키텍처 문서](ARCHITECTURE.md)

## ADR-006: 데이터베이스 변경은 Flyway 마이그레이션으로 관리한다

- **날짜:** 2026-08-21
- **상태:** 채택
- **배경:** H2와 PostgreSQL의 스키마를 같은 순서로 재현하고 변경 이력을 코드 리뷰와 함께 남겨야 한다.
- **결정:** 버전이 붙은 Flyway SQL을 스키마 변경의 기준으로 삼고 JPA는 `ddl-auto=validate`로 매핑만 검증한다.
- **검토한 대안:** Hibernate 자동 생성·갱신, 수동 SQL 적용, Liquibase.
- **장점:** 스키마 변경 순서가 명확하고 로컬·운영에 같은 이력을 적용할 수 있다.
- **단점 및 위험:** 이미 적용된 마이그레이션을 수정하면 체크섬 문제가 생기며, 되돌리기 전략을 별도로 설계해야 한다.
- **재검토 조건:** 복잡한 다중 DB 변경이나 선언형 롤백이 필요해 Flyway만으로 관리하기 어려워질 때.
- **관련 문서 또는 코드:** [V1 마이그레이션](../backend/src/main/resources/db/migration/V1__create_core_tables.sql), [V2 마이그레이션](../backend/src/main/resources/db/migration/V2__add_collection_foundation.sql), [application.yml](../backend/src/main/resources/application.yml)

## ADR-007: 관측 데이터를 먼저 저장하고 재생 가능한 랭킹 스냅샷을 만든다

- **날짜:** 2026-08-21
- **상태:** 채택
- **배경:** 외부 API를 바로 연결하지 않고도 수집 실행 기록, 중복 방지와 랭킹 산정 규칙을 테스트할 기반이 필요하다. 같은 입력이나 같은 날짜의 집계를 반복해도 결과 행이 불필요하게 늘어나면 랭킹을 재현하고 설명하기 어렵다.
- **결정:** 출처(`data_sources`), 실행(`collection_runs`), 관측(`observations`)을 분리해 저장한다. 같은 출처의 실행 키, 외부 ID와 정규화된 내용 지문을 중복 경계로 사용한다. 일간 생성기는 서울 시간 관측치를 점수화해 `ranking_snapshots`에 저장하며, 같은 기준일은 기존 일간 행을 교체한다. 현재 수집기는 테스트 코드에만 두고 외부 API는 호출하지 않는다.
- **검토한 대안:** 외부 응답에서 즉시 점수만 계산하고 원시 관측을 버리는 방식, 실행할 때마다 스냅샷을 누적하는 방식, 외부 ID 하나만으로 중복을 판단하는 방식, 메시지 큐와 별도 수집 마이크로서비스를 먼저 도입하는 방식.
- **장점:** 입력과 결과 사이를 추적할 수 있고 수집·생성을 안전하게 재실행할 수 있다. 테스트용 입력으로 공식과 API 조회까지 검증할 수 있으며, 향후 공식 API 어댑터를 같은 경계에 추가할 수 있다.
- **단점 및 위험:** 원문 저장량과 개인정보·저작권 관리 부담이 생길 수 있다. 내용 지문은 유사하지만 조금 다른 게시물을 잡지 못하고, 반대로 같은 문구의 별개 게시물을 중복으로 볼 수 있다. 현재 점수는 출처 편향과 스팸을 보정하지 않는다.
- **재검토 조건:** 실제 출처 약관이 원문 저장을 제한할 때, 동시 수집 경쟁이 잦아질 때, 유사도 기반 중복 제거가 필요할 때, 또는 수집 부하를 별도 서비스·큐로 분리해야 할 때.
- **관련 문서 또는 코드:** [랭킹 산정 규칙](RANKING_MODEL.md), [V2 마이그레이션](../backend/src/main/resources/db/migration/V2__add_collection_foundation.sql), [수집 서비스](../backend/src/main/java/com/meorang/api/collection/service/ObservationIngestionService.java), [일간 랭킹 생성 서비스](../backend/src/main/java/com/meorang/api/ranking/service/DailyRankingGenerationService.java), [통합 테스트](../backend/src/test/java/com/meorang/api/collection/CollectionRankingIntegrationTest.java)

## ADR-008: 수집 실행 이력과 관측 저장 트랜잭션을 분리한다

- **날짜:** 2026-08-21
- **상태:** 채택
- **배경:** 실행 행과 관측을 한 트랜잭션에 저장하면 수집기나 관측 저장 실패 시 실행 이력까지 롤백된다. 같은 클래스 내부에서 REQUIRES_NEW 메서드를 호출하면 Spring 프록시가 적용되지 않는 문제도 피해야 한다.
- **결정:** 트랜잭션이 없는 ObservationIngestionService가 흐름을 조정한다. 별도 빈인 CollectionRunLifecycleService가 REQUIRES_NEW로 RUNNING 시작과 FAILED 종료를 각각 독립 커밋하고, ObservationPersistenceService는 모든 관측과 COMPLETED 전환을 하나의 트랜잭션으로 처리한다. 실패한 runKey는 종료된 감사 이력으로 재사용하며 재시도는 새 runKey로 요청한다. 동시 같은 runKey는 DB 고유 제약으로 하나만 시작하고, 동시 관측 중복은 패배한 저장 트랜잭션을 한 번 재실행해 중복으로 해석한다.
- **검토한 대안:** 실행·관측을 한 트랜잭션에 저장, 같은 서비스의 내부 REQUIRES_NEW 호출, FAILED 행을 같은 runKey로 초기화해 재시도, 분산 락·메시지 큐 도입.
- **장점:** 불완전한 관측은 남지 않으면서 실패 상태·종료 시각·안전한 오류 분류를 보존한다. 실행 키 멱등성과 동시성 동작을 DB 제약과 짧은 트랜잭션으로 설명할 수 있다.
- **단점 및 위험:** 프로세스 강제 종료 시 RUNNING 행이 남을 수 있다. 트랜잭션이 여러 번 열리고, H2에서 통과한 제약 경쟁이 PostgreSQL의 락 대기·교착 판정과 완전히 같다고 보장할 수 없다.
- **재검토 조건:** 오래된 RUNNING 복구가 필요할 때, 재시도 횟수·백오프 정책이 필요할 때, 실제 수집량이 커져 큐나 작업 분리가 필요할 때, PostgreSQL 동시성 검증에서 다른 전략이 필요할 때.
- **관련 문서 또는 코드:** [랭킹 산정 규칙](RANKING_MODEL.md), [수집 조정자](../backend/src/main/java/com/meorang/api/collection/service/ObservationIngestionService.java), [실행 생명주기](../backend/src/main/java/com/meorang/api/collection/service/CollectionRunLifecycleService.java), [관측 저장](../backend/src/main/java/com/meorang/api/collection/service/ObservationPersistenceService.java)

## ADR-009: 랭킹 산정 이력은 기존 스냅샷 메타데이터로 추적한다

- **날짜:** 2026-08-21
- **상태:** 채택
- **배경:** 생성 결과가 어떤 규칙으로 언제 어떤 날짜를 집계했는지 추적해야 하지만, 현재는 단일 일간 공식과 작은 데이터 규모라 별도 이력 테이블의 운영 비용이 더 크다.
- **결정:** ranking_snapshots에 scoring_version을 추가하고 기존 created_at과 snapshot_date를 생성 시각과 집계 대상일로 사용한다. 한 번 생성한 행은 같은 scoringVersion·generatedAt을 공유한다. API도 scoringVersion, generatedAt, snapshotDate를 반환한다. 관측 기반 일간은 DAILY_V1, 백엔드 데모는 DEMO_SEED_V1, 프런트엔드 대체는 FRONTEND_DEMO_V1이다. 같은 날짜의 순위 번호에는 DB 고유 제약을 둔다.
- **검토한 대안:** ranking_generations 이력 테이블, 공식 전체를 JSON으로 저장, 코드와 문서에만 버전을 기록.
- **장점:** 새 관계와 조인 없이 현재 API·DB에서 규칙 버전과 생성 시각을 확인할 수 있다. 기존 날짜가 서울 시간 하루 범위를 의미하므로 별도 시작·종료 컬럼도 필요하지 않다.
- **단점 및 위험:** 메타데이터가 스타일별 행에 반복되고 재생성하면 이전 생성 시각을 보존하지 않는다. 세부 입력 건수, 코드 커밋과 모델 신뢰도까지는 기록하지 않는다.
- **재검토 조건:** 한 날짜의 생성 시도 이력을 모두 보존해야 할 때, 여러 공식·모델이 동시에 운영될 때, 입력 데이터 계보나 승인 상태가 필요할 때.
- **관련 문서 또는 코드:** [랭킹 산정 규칙](RANKING_MODEL.md), [RankingSnapshot](../backend/src/main/java/com/meorang/api/ranking/domain/RankingSnapshot.java), [일간 생성 서비스](../backend/src/main/java/com/meorang/api/ranking/service/DailyRankingGenerationService.java), [V2 마이그레이션](../backend/src/main/resources/db/migration/V2__add_collection_foundation.sql)

## V2 최초 커밋 전 정리 근거

안정화 당시 Git 마이그레이션 이력에는 V1만 있었고 V2는 미추적 파일이었습니다. Git 원격·배포 설정이 없고 로컬 Docker·영속 PostgreSQL도 확인되지 않아 V2 안에서 수집 제약, scoring_version과 순위 번호 고유 제약을 함께 정리했습니다. 외부 영속 DB에 기존 V2가 적용된 사실이 확인되면 수정된 체크섬을 사용하지 않고 기존 V2를 복구한 뒤 V3로 분리합니다.
