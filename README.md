# 머랭 (머리랭킹)

미용실에 가기 전 어떤 헤어스타일을 선택할지 고민하는 사용자를 위한 기간별 헤어 트렌드 랭킹 서비스입니다.

## 현재 구현 범위

- 일간·주간·월간 헤어스타일 랭킹
- 헤어스타일 검색 및 카테고리 필터
- 반응형 랜딩 페이지
- 생성형 AI 헤어스타일 이미지와 화면 내 AI 표시
- 0~5개·0.5 단위의 머랭쿠키 평점과 머랭이 마스코트
- Spring Boot 기반 스타일·랭킹 REST API
- H2 로컬 DB와 PostgreSQL 운영 프로필
- API 장애 시에도 확인 가능한 Frontend 데모 데이터

## 기술 구성

이미지 제작 기준과 파일 목록은 [생성형 AI 헤어 이미지 가이드](docs/AI_IMAGES.md)에 기록합니다.

- Frontend: Next.js, TypeScript, Tailwind CSS
- Backend: Java 21, Spring Boot, Spring Data JPA, Flyway
- Database: H2(local), PostgreSQL(production)
- Test: JUnit 5, MockMvc

## 폴더 구조

```text
hair-rank/
├─ frontend/   # 사용자가 보는 Next.js 화면
├─ backend/    # Spring Boot API와 랭킹 도메인
└─ docs/       # 기획·구조·개발 기록
```

## 로컬 실행

### Frontend

```powershell
cd C:\hair-rank\frontend
pnpm install
pnpm dev
```

브라우저에서 `http://localhost:3000`을 엽니다.

### Backend

Java 21이 준비된 터미널에서 실행합니다.

```powershell
cd C:\hair-rank\backend
.\gradlew.bat bootRun
```

- API: `http://localhost:8080/api/rankings?period=daily`
- API 문서: `http://localhost:8080/swagger-ui.html`
- 상태 확인: `http://localhost:8080/actuator/health`

기본 프로필은 별도의 설치가 필요 없는 H2 메모리 DB를 사용합니다. PostgreSQL로 실행하려면 환경 변수를 설정하고 `prod` 프로필을 사용합니다.

## Git 작업 원칙

1. 기능마다 `feature/...` 브랜치를 만듭니다.
2. 변경 전후에 `git status`와 `git diff`를 확인합니다.
3. 기능·수정·문서 단위로 작은 커밋을 남깁니다.
4. `.env`와 API 키는 절대로 커밋하지 않습니다.

## 다음 개발 목표

1. 네이버 데이터랩 API 연동
2. 수집 데이터 정규화 및 중복 방지
3. AI 감정 분석 배치
4. 실제 랭킹 스냅샷 생성
5. 관리자 검수 화면과 배포

