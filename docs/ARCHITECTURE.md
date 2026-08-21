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

### 현재 데이터 모델

```text
hair_styles (1) ──────────── (N) ranking_snapshots
                      ranking_snapshots.hair_style_id
```

| 테이블 | 역할 | 주요 제약 |
|---|---|---|
| `hair_styles` | 스타일 이름, slug, 카테고리, 길이, 설명, 관리 난이도, 톤, 태그 | `slug` 고유 |
| `ranking_snapshots` | 스타일별 기간·날짜의 순위와 점수 | `hair_style_id + period + snapshot_date` 고유 |

`ranking_snapshots.hair_style_id`가 `hair_styles.id`를 참조합니다. 기간은 일간·주간·월간이며, 랭킹 점수와 긍정 반응 비율도 스냅샷에 저장합니다. Flyway가 두 프로필의 스키마를 만들고 JPA는 `validate`로 매핑을 확인합니다.

현재 `hair_styles`에는 이미지 경로나 바이너리를 저장하지 않습니다. 화면 이미지는 `frontend/src/lib/style-images.ts`가 스타일 slug를 `frontend/public/images/hairstyles`의 파일 경로에 매핑합니다.

### 로컬과 운영 프로필

| 구분 | 기본 로컬 | `prod` |
|---|---|---|
| DB | 메모리 H2(PostgreSQL 호환 모드) | PostgreSQL |
| 접속 설정 | `application.yml`의 고정 로컬 값 | `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` |
| 데모 시드 | 항상 활성화 | `SEED_DEMO_DATA`, 기본 `false` |
| 데이터 수명 | 서버 종료 시 소멸 | PostgreSQL 볼륨·서버 정책에 따라 유지 |
| Flyway/JPA | Flyway 사용, JPA validate | Flyway 사용, JPA validate |

### CORS 경계

Spring Boot의 CORS 설정은 `/api/**`에만 적용됩니다. 허용 Origin은 `FRONTEND_ORIGIN` 한 개이며 기본값은 `http://localhost:3000`, 허용 메서드는 현재 `GET`입니다. Swagger UI와 Actuator 경로는 이 API CORS 매핑 대상이 아닙니다.

### 아직 없는 구성

외부 API 수집, 원문 저장, 정규화, 중복 제거, 감정 분석, 자동 배치, 실제 데이터 기반 집계, “가장 최근 실제 랭킹” 유지 정책은 현재 코드에 없습니다.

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

1. **수집**: 출처, 외부 식별자, 수집 시각, 검색 키워드와 원문을 보존합니다.
2. **정규화·중복 제거**: 같은 게시물과 같은 헤어스타일 표현을 하나의 기준으로 연결합니다.
3. **감정 분석**: 긍정·중립·부정 결과와 모델 버전을 저장해 재현 가능하게 만듭니다.
4. **배치**: 일간·주간·월간 단위로 언급량, 증가율, 반응을 계산합니다.
5. **실제 랭킹 생성**: 계산 근거와 데이터 수를 포함한 스냅샷을 저장합니다.
6. **최근 랭킹 유지**: 수집이나 배치가 실패하면 새 결과를 만들지 않고 마지막으로 성공한 실제 스냅샷을 제공합니다.

현재 프런트엔드 데모 대체 기능은 백엔드 장애 시 화면을 유지하기 위한 장치입니다. To-Be의 “최근 실제 랭킹 유지”는 서버가 검증된 과거 스냅샷을 제공하는 별도 정책이므로 서로 다릅니다.
