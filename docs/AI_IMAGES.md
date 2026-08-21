# 머랭 생성형 AI 헤어 이미지 가이드

## 적용 원칙

- 헤어스타일 이미지는 실제 인물을 복제하지 않은 생성형 AI 이미지로 제작합니다.
- 모델은 모두 성인으로 설정하며, 머리 모양과 질감이 카드 안에서 명확히 보여야 합니다.
- 이미지 안에는 글자, 로고, 워터마크를 넣지 않습니다.
- 화면에는 `AI` 또는 `AI 생성 이미지` 배지를 표시합니다.
- 결과 사진은 스타일 참고용이며 실제 시술 결과를 보장하지 않습니다.

## 현재 이미지

| 파일 | 스타일 |
| --- | --- |
| `shadow-perm.png` | 쉐도우펌 |
| `layered-cut.png` | 레이어드컷 |
| `build-perm.png` | 빌드펌 |
| `comma-hair.png` | 콤마헤어 |
| `hush-cut.png` | 허쉬컷 |

저장 위치: `frontend/public/images/hairstyles/`

## 공통 프롬프트

```text
Use case: photorealistic-natural
Asset type: hairstyle ranking card image for the Korean web service "머랭"
Scene/backdrop: minimal warm ivory studio backdrop with a very subtle muted plum gradient, no props.
Style/medium: photorealistic contemporary Korean salon catalog photography, authentic skin and individual hair-strand texture, tasteful and approachable.
Composition/framing: square crop, head and upper shoulders, slight three-quarter angle, complete hairstyle inside frame with comfortable margins.
Lighting/mood: soft diffused studio daylight, warm and calm, natural color balance.
Constraints: adult subject only; realistic achievable hairstyle; no text; no letters; no logos; no watermark; no hair accessories; no hands near the hair.
Avoid: plastic skin, extreme retouching, fantasy hair, busy background, cropped-off hairstyle, duplicate people.
```

## 스타일별 핵심 프롬프트

- 쉐도우펌: 한국인 성인 남성, 부드러운 레이어 컬, 정수리와 앞머리의 자연스러운 볼륨
- 레이어드컷: 한국인 성인 여성, 긴 딥 체스트넛 헤어, 얼굴선을 감싸는 층과 가벼운 끝선
- 빌드펌: 한국인 성인 여성, 미디엄 길이, C컬과 S컬이 턱선부터 어깨까지 쌓이는 볼륨
- 콤마헤어: 한국인 성인 남성, 짧고 단정한 옆머리, 이마가 일부 보이는 쉼표 모양 앞머리
- 허쉬컷: 한국인 성인 여성, 미디엄 길이, 가볍게 분리된 층과 깃털 같은 질감의 끝선

## 생성 기록

- 생성 방식: Codex 내장 이미지 생성 도구
- 생성일: 2026-08-21
- 원본 입력 이미지: 없음
