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
- **관련 문서 또는 코드:** [V1 마이그레이션](../backend/src/main/resources/db/migration/V1__create_core_tables.sql), [application.yml](../backend/src/main/resources/application.yml)
