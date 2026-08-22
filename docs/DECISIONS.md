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
- **관련 문서 또는 코드:** [V1 마이그레이션](../backend/src/main/resources/db/migration/V1__create_core_tables.sql), [V2 마이그레이션](../backend/src/main/resources/db/migration/V2__add_collection_foundation.sql), [V3 마이그레이션](../backend/src/main/resources/db/migration/V3__add_naver_blog_collection.sql), [application.yml](../backend/src/main/resources/application.yml)

## ADR-007: 관측 데이터를 먼저 저장하고 재생 가능한 랭킹 스냅샷을 만든다

- **날짜:** 2026-08-21
- **상태:** 채택
- **배경:** 외부 API를 바로 연결하지 않고도 수집 실행 기록, 중복 방지와 랭킹 산정 규칙을 테스트할 기반이 필요하다. 같은 입력이나 같은 날짜의 집계를 반복해도 결과 행이 불필요하게 늘어나면 랭킹을 재현하고 설명하기 어렵다.
- **결정:** 출처(`data_sources`), 실행(`collection_runs`), 관측(`observations`)을 분리해 저장한다. 같은 출처의 실행 키, 외부 ID와 정규화된 내용 지문을 중복 경계로 사용한다. 일간 생성기는 서울 시간 관측치를 점수화해 `ranking_snapshots`에 저장하며, 같은 기준일은 기존 일간 행을 교체한다. 수집 계약은 테스트 수집기와 네이버 블로그 실제 수집기가 함께 사용한다.
- **검토한 대안:** 외부 응답에서 즉시 점수만 계산하고 원시 관측을 버리는 방식, 실행할 때마다 스냅샷을 누적하는 방식, 외부 ID 하나만으로 중복을 판단하는 방식, 메시지 큐와 별도 수집 마이크로서비스를 먼저 도입하는 방식.
- **장점:** 입력과 결과 사이를 추적할 수 있고 수집·생성을 안전하게 재실행할 수 있다. 테스트용 입력으로 공식과 API 조회까지 검증하며 네이버 실제 어댑터도 같은 검증·중복·실패 경계를 재사용한다.
- **단점 및 위험:** 원문 저장량과 개인정보·저작권 관리 부담이 생길 수 있다. 내용 지문은 유사하지만 조금 다른 게시물을 잡지 못하고, 반대로 같은 문구의 별개 게시물을 중복으로 볼 수 있다. 현재 점수는 출처 편향과 스팸을 보정하지 않는다.
- **재검토 조건:** 실제 출처 약관이 원문 저장을 제한할 때, 동시 수집 경쟁이 잦아질 때, 유사도 기반 중복 제거가 필요할 때, 또는 수집 부하를 별도 서비스·큐로 분리해야 할 때.
- **관련 문서 또는 코드:** [랭킹 산정 규칙](RANKING_MODEL.md), [V2 마이그레이션](../backend/src/main/resources/db/migration/V2__add_collection_foundation.sql), [V3 마이그레이션](../backend/src/main/resources/db/migration/V3__add_naver_blog_collection.sql), [수집 서비스](../backend/src/main/java/com/meorang/api/collection/service/ObservationIngestionService.java), [일간 랭킹 생성 서비스](../backend/src/main/java/com/meorang/api/ranking/service/DailyRankingGenerationService.java), [통합 테스트](../backend/src/test/java/com/meorang/api/collection/CollectionRankingIntegrationTest.java)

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
- **결정:** ranking_snapshots에 scoring_version을 추가하고 기존 created_at과 snapshot_date를 생성 시각과 집계 대상일로 사용한다. 한 번 생성한 행은 같은 scoringVersion·generatedAt을 공유한다. API도 scoringVersion, generatedAt, snapshotDate를 반환한다. 관측 기반 일간은 DAILY_V1, 검색 관심도 기반 일간은 DAILY_V2, 백엔드 데모는 DEMO_SEED_V1, 프런트엔드 대체는 FRONTEND_DEMO_V1이다. 같은 날짜의 순위 번호에는 DB 고유 제약을 둔다.
- **검토한 대안:** ranking_generations 이력 테이블, 공식 전체를 JSON으로 저장, 코드와 문서에만 버전을 기록.
- **장점:** 새 관계와 조인 없이 현재 API·DB에서 규칙 버전과 생성 시각을 확인할 수 있다. 기존 날짜가 서울 시간 하루 범위를 의미하므로 별도 시작·종료 컬럼도 필요하지 않다.
- **단점 및 위험:** 메타데이터가 스타일별 행에 반복되고 재생성하면 이전 생성 시각을 보존하지 않는다. 세부 입력 건수, 코드 커밋과 모델 신뢰도까지는 기록하지 않는다.
- **재검토 조건:** 한 날짜의 생성 시도 이력을 모두 보존해야 할 때, 여러 공식·모델이 동시에 운영될 때, 입력 데이터 계보나 승인 상태가 필요할 때.
- **관련 문서 또는 코드:** [랭킹 산정 규칙](RANKING_MODEL.md), [RankingSnapshot](../backend/src/main/java/com/meorang/api/ranking/domain/RankingSnapshot.java), [일간 생성 서비스](../backend/src/main/java/com/meorang/api/ranking/service/DailyRankingGenerationService.java), [V2 마이그레이션](../backend/src/main/resources/db/migration/V2__add_collection_foundation.sql)

## ADR-010: 네이버 블로그 공식 API 수집은 명시적 서버 시작 옵션으로 실행한다

- **날짜:** 2026-08-21
- **상태:** 채택
- **배경:** 실제 외부 관측으로 수집 기반을 검증하되, 아직 관리자 API·자동 스케줄러·AI 감정 분석까지 범위를 넓히지 않고 API 호출량과 비용을 통제해야 한다. 사용자가 발급한 키는 새 NAVER API HUB Application의 블로그 검색 API용이다.
- **결정:** `https://naverapihub.apigw.ntruss.com/search/v1/blog`과 `X-NCP-APIGW-API-KEY-ID`, `X-NCP-APIGW-API-KEY` 헤더를 사용한다. 기본값은 비활성이며 `NAVER_BLOG_COLLECT_ON_STARTUP=true`인 서버 시작 시 서울 시간 오늘을 한 번 수집한다. 외부 호출에는 기본 연결 3초·응답 10초 제한을 두고 0초보다 큰 환경 변수만 허용한다. 등록된 스타일 이름별 날짜순 검색 결과를 하루 범위로 거르고 HTML 표시 태그를 제거한다. 같은 글의 여러 스타일 언급을 보존하기 위해 스타일 slug와 원문 URL의 SHA-256을 외부 ID로 사용하고 URL은 V3의 nullable `source_url`에 보존한다. API가 주지 않는 반응 수와 감정은 0과 UNKNOWN으로 저장한다. 기본 호출량은 스타일당 100개 한 페이지다.
- **검토한 대안:** 이전 네이버 개발자 센터 엔드포인트와 헤더 사용, 블로그 HTML 크롤링, 시작 시 항상 실행, 공개 관리자 실행 API, 즉시 스케줄러 도입, 제공되지 않은 반응·감정 값 추정.
- **장점:** 공식 API와 현재 발급 체계를 사용하고 기존 실패 이력·검증·중복 트랜잭션을 재사용한다. 기본 비활성과 낮은 페이지 수로 개발 중 의도하지 않은 호출을 피하고, 원문 링크를 통해 관측 근거를 확인할 수 있다.
- **단점 및 위험:** 검색 응답은 전체 본문이 아닌 제목·요약이며 작성일은 날짜 단위라 하루 안의 정확한 최신성을 알 수 없다. 키워드 검색 편향, 같은 글의 다중 스타일 집계, API 한도·요금과 약관 변경을 운영 전에 검토해야 한다. 시작 1회 방식은 장기 운영 자동화가 아니다.
- **재검토 조건:** 자동 일정을 도입할 때, 전체 본문이나 작성자 중복 완화가 필요할 때, API 정책·주소·인증 방식이 바뀔 때, 수집량이 커져 별도 작업 큐가 필요할 때.
- **관련 문서 또는 코드:** [NAVER 블로그 검색 API](https://api.ncloud-docs.com/docs/naver-api-hub-search-blog), [NAVER API HUB 마이그레이션](https://guide.ncloud-docs.com/docs/apihub-migration), [네이버 수집기](../backend/src/main/java/com/meorang/api/collection/naver/NaverBlogObservationCollector.java), [시작 실행기](../backend/src/main/java/com/meorang/api/collection/naver/NaverBlogDailyCollectionRunner.java), [V3 마이그레이션](../backend/src/main/resources/db/migration/V3__add_naver_blog_collection.sql)

## ADR-011: 수집 데이터 확인 기능은 로컬 읽기 전용 경계로 둔다

- **날짜:** 2026-08-21
- **상태:** 채택
- **배경:** 실제 네이버 수집기를 실행한 뒤 어떤 실행과 관측 값이 저장됐는지 코드나 로그만이 아니라 브라우저에서 확인할 방법이 필요하다. 반면 API 키, 내부 중복 식별자와 실패 원문을 일반 응답에 노출하거나 인증 없는 관리자 기능을 운영에 공개하면 안 된다.
- **결정:** 기본 로컬 프로필은 H2 Console, `GET /api/collections/naver-blog`와 `GET /api/collections/naver-keywords`를 활성화하고 Next.js `/collections`가 최근 실행, 스타일 관측, 키워드별 블로그 결과와 상대 검색 관심도를 표시한다. 개발자는 직접 주소로 접근하며 전역 사용자 메뉴에는 이 경로를 노출하지 않는다. 조회 서비스는 읽기 전용 트랜잭션을 사용하고 요청 `limit`을 1~100으로 제한한다. 응답에서 API 자격 증명, 외부 ID, 내용 지문과 내부 실패 메시지를 제외한다. `prod` 프로필은 수집 확인 API를 기본 비활성화하고 H2 Console은 항상 비활성화한다.
- **검토한 대안:** H2 Console만 제공, Swagger UI에서 저장소 엔티티 전체를 조회, 인증 없는 운영 관리자 API 상시 제공, 인증·권한·수정 기능까지 갖춘 관리자 화면을 즉시 구현.
- **장점:** 초보 개발자도 저장 결과와 원문 링크를 눈으로 확인할 수 있고 수집 이력·중복 수치를 빠르게 진단할 수 있다. 운영 데이터 노출 범위는 명시적 설정으로 분리되고 내부 식별 정보가 DTO 경계를 넘지 않는다.
- **단점 및 위험:** 메모리 H2는 재시작하면 데이터가 사라진다. 로컬 프로필을 공개 서버에 잘못 배포하거나 prod에서 조회 기능을 명시적으로 켜면 인증 없는 제목·요약이 노출될 수 있다. 이 화면은 검수 승인·삭제·재수집을 수행하는 관리자 도구가 아니다.
- **재검토 조건:** 실제 운영 데이터 검수자가 생길 때, 사용자 인증과 역할 기반 권한이 도입될 때, 관측 원문 보존 정책이 바뀔 때, 조회·수정 감사 이력 또는 페이지네이션이 필요할 때.
- **관련 문서 또는 코드:** [아키텍처 문서](ARCHITECTURE.md), [스타일 관측 확인 컨트롤러](../backend/src/main/java/com/meorang/api/collection/controller/CollectionInspectionController.java), [키워드 확인 컨트롤러](../backend/src/main/java/com/meorang/api/collection/controller/KeywordCollectionController.java), [키워드 확인 서비스](../backend/src/main/java/com/meorang/api/collection/service/KeywordCollectionInspectionService.java), [수집 확인 화면](../frontend/src/app/collections/page.tsx), [로컬 설정](../backend/src/main/resources/application.yml), [운영 설정](../backend/src/main/resources/application-prod.yml)

## ADR-012: 작은 키워드 카탈로그로 탐색하고 블로그 원본과 검색 관심도를 분리한다

- **날짜:** 2026-08-22
- **상태:** 채택
- **배경:** “머리”, “헤어스타일” 같은 넓은 검색어만 사용하면 어떤 스타일이 주목받는지 구분하기 어렵고, 처음부터 수백 개 키워드를 운영하면 호출량과 검수 비용이 커진다. 블로그 검색 결과 수와 검색어 트렌드 비율은 성격과 기준이 다르므로 하나의 점수처럼 바로 합치면 실제보다 과장될 수 있다.
- **결정:** 코드가 관리하는 초기 카탈로그를 공통·남성 중심·여성 중심 대상과 발견용·스타일용·가격용 용도로 나눈 39개 그룹으로 시작한다. 띄어쓰기와 대표 동의어는 같은 그룹에 넣고, 구체적인 스타일 후보는 스타일용으로 분류한다. 블로그 검색 결과는 `keyword_blog_results`, 검색어 트렌드는 `search_trend_points`에 따로 저장한다. 검색어 트렌드는 모든 호출 배치에 “헤어스타일·머리스타일” 기준 그룹을 포함하고 후보 4개씩 호출한 뒤 같은 날짜의 기준 비율 대비 값으로 정규화한다. 블로그 결과는 발견·근거 확인용으로 유지해 랭킹에 반영하지 않는다. 검색 관심도는 STYLE 목적이며 `hair_styles`에 연결된 그룹만 DAILY_V2 입력으로 사용한다. 실제 호출은 기본 비활성 서버 시작 옵션으로만 허용하고 화면과 API는 읽기 전용으로 둔다.
- **검토한 대안:** 처음부터 수백 개 키워드를 등록, 넓은 검색어 하나만 수집, 블로그 결과 수만으로 순위 결정, API가 반환한 배치별 원본 비율을 그대로 비교, 검수 없이 기존 랭킹 공식에 즉시 합산, 인증 없는 수동 실행 API 제공.
- **장점:** 작은 범위에서 실제 결과 품질을 눈으로 확인하며 키워드를 늘릴 수 있다. 대상·용도 필터로 탐색어와 구체적인 스타일, 가격 자료를 구분하고 같은 기준 그룹을 사용해 여러 API 호출 배치의 상대 관심도를 비교할 수 있다. 원본과 랭킹의 경계가 명확해 잘못된 데이터가 사용자 랭킹으로 바로 노출되지 않는다.
- **단점 및 위험:** 키워드 목록은 수동 편집이라 운영자의 관점과 성별 중심 분류 편향이 들어갈 수 있다. 별칭 수만큼 블로그 호출량이 증가하고 검색 결과는 제목·요약뿐이다. 검색어 트렌드 값은 실제 검색 횟수가 아니며 기준 그룹 비율이 0인 날짜는 정규화할 수 없다. 가격용 글만으로 평균 가격을 계산할 수 없다.
- **재검토 조건:** 저장 결과에서 유효한 새 스타일 후보가 반복 발견될 때, API 호출량이나 비용이 한도에 가까워질 때, 기준 그룹이 0이거나 불안정해 비교 품질이 떨어질 때, 키워드 승인·중지용 관리자 기능이 필요할 때, 또는 검증된 데이터를 실제 랭킹 공식에 반영할 때.
- **관련 문서 또는 코드:** [랭킹 산정 규칙](RANKING_MODEL.md), [아키텍처 문서](ARCHITECTURE.md), [V4 마이그레이션](../backend/src/main/resources/db/migration/V4__add_keyword_trend_analysis.sql), [키워드 카탈로그](../backend/src/main/java/com/meorang/api/collection/keyword/KeywordCatalogInitializer.java), [키워드 블로그 수집기](../backend/src/main/java/com/meorang/api/collection/naver/NaverKeywordBlogCollector.java), [검색어 트렌드 수집기](../backend/src/main/java/com/meorang/api/collection/naver/NaverSearchTrendCollector.java), [키워드 확인 화면](../frontend/src/components/keyword-inspection-panel.tsx)
## ADR-013: 첫 실제 일간 랭킹은 검색 관심도만으로 생성한다

- **날짜:** 2026-08-22
- **상태:** 채택
- **배경:** 실제 수집에서 86개 블로그 검색어가 3,814건을 가져왔고 URL 기준 769건을 중복 처리했지만, 서로 다른 URL의 동일 홍보 문구와 `투 블럭` 장난감 같은 비관련 결과가 남았다. 검증 전 블로그 행 수를 점수에 넣으면 게시 빈도와 광고량을 유행으로 오해할 수 있다. 반면 검색어 트렌드는 등록된 그룹의 상대 관심도와 시간 변화를 일관된 형식으로 제공한다.
- **결정:** 첫 실제 일간 산정 버전을 `DAILY_V2`로 정하고 STYLE 목적이며 `hair_styles`에 연결된 그룹만 계산한다. 이번 달 기준일까지의 정규화 관심도를 최대 80점으로 상대 환산하고 전월 같은 기간 대비 증감률을 -20~+20점으로 보정한 뒤 0~100으로 제한한다. 블로그 행 수와 감정은 점수에서 제외한다. 검색어 트렌드 수집 완료 후 같은 서버 시작 흐름에서 DAILY_V2를 생성하고 일간 데모 시드를 제거한다. V5는 스냅샷에 관심도·증감률을, 블로그 결과에 내용 지문을 추가한다. 동일 URL 외에 그룹 내 동일 내용도 건너뛴다. 투블럭은 단독 검색어를 제거하고 장난감 표식 거부와 머리 문맥 필수 규칙을 함께 적용한다.
- **검토한 대안:** 블로그 행 수만으로 순위 생성, 검색 관심도와 블로그 건수를 즉시 혼합, AI로 모든 글을 분류한 뒤 시작, 검색 관심도 최신 하루 값만 사용, 기존 데모를 실제 랭킹보다 최신 날짜로 유지.
- **장점:** 현재 데이터 품질로 설명 가능한 실제 신호만 사용하고 광고성 게시물 편향을 랭킹에서 차단한다. 점수 구성과 입력 기간을 재현할 수 있으며 API와 화면에서 관심도·증감률을 직접 제시할 수 있다. 같은 날짜 재생성과 이전 DAILY_V2 대비 순위 변화도 안정적으로 처리한다.
- **단점 및 위험:** 검색 관심도는 실제 검색 횟수가 아니며 카탈로그에 없는 새 스타일을 발견하지 못한다. 기준 그룹이 0인 날짜는 정규화할 수 없고, 현재는 스타일 DB에 연결된 5개만 랭킹 대상이다. 서버 시작 옵션이므로 자동 일정이 아니며 주간·월간은 계속 데모다. 정확히 같은 내용만 지문으로 제거하므로 문구를 조금 바꾼 스팸은 남는다. 투블럭 문맥 규칙은 단순 표식 기반이라 새로운 장난감 표현을 놓치거나 드문 실제 헤어 글을 제외할 수 있다.
- **재검토 조건:** 유사 문구·작성자 스팸 제거의 정밀도와 재현율이 검증될 때, 블로그 고유 관련 글 증가율을 보조 점수로 사용할 근거가 생길 때, 스타일 후보 승인 흐름이 만들어질 때, 또는 실제 사용자 행동 데이터가 쌓일 때.
- **관련 문서 또는 코드:** [랭킹 산정 규칙](RANKING_MODEL.md), [V5 마이그레이션](../backend/src/main/resources/db/migration/V5__add_trend_ranking_metadata_and_blog_fingerprint.sql), [검색 관심도 랭킹 생성기](../backend/src/main/java/com/meorang/api/ranking/service/SearchTrendRankingGenerationService.java), [키워드 카탈로그](../backend/src/main/java/com/meorang/api/collection/keyword/KeywordCatalogInitializer.java), [블로그 저장 서비스](../backend/src/main/java/com/meorang/api/collection/keyword/blog/KeywordBlogPersistenceService.java), [랭킹 화면](../frontend/src/components/ranking-board.tsx)
## V2 최초 커밋 전 정리 근거

안정화 당시 Git 마이그레이션 이력에는 V1만 있었고 V2는 미추적 파일이었습니다. Git 원격·배포 설정이 없고 로컬 Docker·영속 PostgreSQL도 확인되지 않아 V2 안에서 수집 제약, scoring_version과 순위 번호 고유 제약을 함께 정리했습니다. 그 뒤 V2가 첫 기능 커밋에 포함됐으므로 더 이상 수정하지 않으며, 네이버 출처와 원문 URL 변경은 V3로 분리했습니다.
