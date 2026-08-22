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
| `trends/layered-cut-spotlight-v1.png` | 실제 DAILY_V2 1위가 레이어드컷일 때 표시하는 가로형 트렌드 참고 이미지 |

스타일 카드 이미지는 `frontend/public/images/hairstyles/`, 트렌드 참고 이미지는 `frontend/public/images/trends/`에 저장합니다.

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

## 레이어드컷 트렌드 참고 이미지 프롬프트

```text
Use case: photorealistic-natural
Asset type: HairRank "머랭" website trend spotlight image
Primary request: a polished but natural salon editorial photo clearly showcasing a long layered haircut, representing the current top-ranked hairstyle
Scene/backdrop: warm minimal contemporary hair salon with softly blurred cream and muted plum background
Subject: one adult East Asian woman, chest-up three-quarter view, long healthy dark brown hair with clearly visible airy face-framing layers and soft movement; natural expression
Style/medium: photorealistic premium beauty editorial photography with realistic skin and individual hair strands
Composition/framing: landscape composition, subject centered slightly to the right, hair fully visible with breathing room, suitable for a responsive website card
Lighting/mood: soft window light, warm refined mood, gentle contrast
Color palette: cream, warm brown, subtle muted plum accents
Constraints: no text, no logos, no watermark, no salon brand, no extra people, no hair tools blocking the hairstyle, hairstyle must be clearly recognizable as long layered cut
Avoid: plastic skin, exaggerated glamour, fantasy hair, heavy retouching, cropped-off hair, distorted hands or facial features
```

이 이미지는 수집 증거 자체가 아니라 현재 1위 스타일을 설명하는 AI 참고 자료입니다. 홈페이지는 `DAILY_V2` 응답의 1위 slug가 `layered-cut`일 때 이 전용 이미지를 사용하고, 다른 스타일이 1위면 기존 slug 이미지 매핑을 사용합니다.

## 트렌드 점수 환산 머랭쿠키와 마스코트

| 파일 | 용도 |
| --- | --- |
| `meringue-rating-cookie.png` | 트렌드 점수를 5개 기준으로 환산해 보여주는 작은 머랭쿠키 |
| `meorangi-mascot.png` | 팔과 다리가 있는 머랭이 마스코트 |

저장 위치: `frontend/public/images/brand/`

### 트렌드 점수 환산

```text
쿠키 개수 = round(clamp(트렌드 점수, 0, 100) / 10) / 2
```

- 트렌드 점수 92.8 → 머랭쿠키 4.5개
- 트렌드 점수 81.7 → 머랭쿠키 4개
- 항상 0~5개 범위를 유지하며 0.5개 단위로 표시합니다.
- 반쪽 쿠키는 별도 이미지를 만들지 않고 동일 쿠키의 왼쪽 절반을 채워 표현합니다.

### 점수 환산 쿠키 프롬프트

```text
Use case: stylized-concept
Asset type: tiny UI rating icon for the Korean hairstyle ranking website "머랭"
Primary request: one original cute meringue cookie icon that replaces a star in a 0-to-5 rating control.
Subject: one warm-ivory three-tier piped meringue with toasted peach edges, tiny dark-plum eyes and smile, and coral cheeks; no arms or legs.
Style/medium: polished kawaii 2D digital sticker, readable at 16–24 pixels.
Color palette: warm ivory #FFF8E8, muted coral #EF7A62, deep plum #3B2945.
Constraints: genuine transparent background; exactly one cookie; no text, logo, watermark, frame, or extra objects.
```

### 머랭이 마스코트 프롬프트

```text
Use case: stylized-concept
Asset type: transparent website mascot cutout
Input images: the rating cookie is the exact identity reference.
Primary request: preserve the cookie body, face, color, texture, and swirl silhouette; add simple deep-plum stick-figure arms and legs.
Pose: one arm waves hello, feet slightly apart, all limbs visible.
Style/medium: the same kawaii cookie with intentionally simple doodle limbs and small coral shoes.
Constraints: genuine transparent background; one character; no text, logo, watermark, props, extra limbs, or redesign.
```

## 생성 기록

- 생성 방식: Codex 내장 이미지 생성 도구
- 생성일: 기존 이미지 2026-08-21, 레이어드컷 트렌드 참고 이미지 2026-08-22
- 원본 입력 이미지: 헤어 사진과 점수 환산 쿠키는 없음, 머랭이 마스코트는 환산 쿠키를 디자인 기준으로 사용
