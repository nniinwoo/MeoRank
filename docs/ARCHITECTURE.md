# 머랭 아키텍처

## 처리 흐름

```text
네이버·YouTube·X 공식 API
          ↓
Spring 수집 서비스
          ↓
정규화·중복 제거·감정 분석
          ↓
PostgreSQL 일자별 지표 및 랭킹 스냅샷
          ↓
Spring Boot REST API
          ↓
Next.js 사용자 화면
```

## 첫 버전 설계 원칙

- 마이크로서비스 대신 하나의 Spring Boot 애플리케이션으로 시작한다.
- 외부 API 호출 결과는 저장하고 같은 원문을 반복 분석하지 않는다.
- 사용자가 페이지를 열 때 AI를 호출하지 않고 배치에서 미리 분석한다.
- 외부 API가 실패해도 가장 최근 랭킹을 계속 제공한다.
- 랭킹 점수의 근거와 데이터 수를 사용자에게 공개한다.

## 배포 매핑

| 개발 기술 | 초기 배포 후보 | AWS 확장 후보 |
|---|---|---|
| Next.js | Vercel | Amplify Hosting |
| Spring Boot | Render | App Runner 또는 ECS |
| PostgreSQL | Supabase | RDS PostgreSQL |
| 정기 실행 | GitHub Actions | EventBridge |
| 이미지 | Supabase Storage 또는 R2 | S3 |

