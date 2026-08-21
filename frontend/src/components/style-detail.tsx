import Image from "next/image";
import Link from "next/link";
import { BackButton } from "@/components/back-button";
import { getStyleImage } from "@/lib/style-images";
import type { HairStyle } from "@/lib/types";

export function StyleDetailView({ style }: { style: HairStyle }) {
  return (
    <section className="detail-section" aria-labelledby="style-detail-title">
      <nav className="detail-navigation" aria-label="스타일 상세 페이지 이동">
        <BackButton />
        <Link href="/#styles">스타일 목록으로 이동</Link>
      </nav>

      <article className={`detail-card detail-${style.tone}`}>
        <div className="detail-art">
          <Image
            className="detail-photo"
            src={getStyleImage(style.slug)}
            alt={`${style.name} 헤어스타일 AI 예시 이미지`}
            fill
            priority
            sizes="(max-width: 700px) 100vw, 48vw"
          />
          <span className="detail-image-badge">AI 생성 이미지</span>
        </div>

        <div className="detail-copy">
          <span className="section-kicker">STYLE DETAIL</span>
          <p className="detail-category">{style.category} · {style.lengthType}</p>
          <h1 id="style-detail-title">{style.name}</h1>
          <p className="detail-description">{style.description}</p>

          <dl className="detail-facts">
            <div>
              <dt>카테고리</dt>
              <dd>{style.category}</dd>
            </div>
            <div>
              <dt>머리 길이</dt>
              <dd>{style.lengthType}</dd>
            </div>
            <div>
              <dt>손질 난이도</dt>
              <dd>{style.maintenanceLevel}</dd>
            </div>
          </dl>

          <div className="detail-tags">
            <strong>스타일 태그</strong>
            <ul aria-label="스타일 태그">
              {style.tags.map((tag) => <li key={tag}>#{tag}</li>)}
            </ul>
          </div>

          <aside className="detail-ai-note">
            <span aria-hidden="true">✦</span>
            <div>
              <strong>이미지를 참고용으로 봐주세요</strong>
              <p>생성형 AI로 만든 예시 이미지로, 얼굴형·모질·시술 방법에 따라 실제 결과가 달라질 수 있습니다.</p>
            </div>
          </aside>
        </div>
      </article>
    </section>
  );
}
