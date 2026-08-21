import Image from "next/image";
import { demoRankings } from "@/lib/mock-data";
import { getStyleImage } from "@/lib/style-images";

export function StyleCatalog() {
  return (
    <section className="section catalog-section" id="styles">
      <div className="section-heading compact">
        <div>
          <span className="section-kicker">STYLE FINDER</span>
          <h2>취향대로 골라보세요</h2>
        </div>
        <a className="text-button" href="#ranking">전체 스타일 보기 ↗</a>
      </div>
      <div className="filter-chips" aria-label="스타일 분류">
        <button className="active">전체</button><button>펌</button><button>커트</button>
        <button>숏</button><button>미디엄</button><button>롱</button>
      </div>
      <div className="catalog-grid">
        {demoRankings.slice(0, 4).map((item, index) => (
          <article className={`catalog-card catalog-${item.tone}`} key={item.slug}>
            <div className="catalog-art">
              <Image
                className="catalog-photo"
                src={getStyleImage(item.slug)}
                alt={`${item.name} 헤어스타일 예시`}
                fill
                sizes="(max-width: 700px) 50vw, (max-width: 1000px) 50vw, 25vw"
              />
              <span className="catalog-number">0{index + 1}</span>
              <span className="ai-image-badge">AI 생성 이미지</span>
            </div>
            <div className="catalog-copy">
              <span>{item.category} · {item.lengthType}</span>
              <h3>{item.name}</h3>
              <p>{item.tags.join(" · ")}</p>
            </div>
          </article>
        ))}
      </div>
    </section>
  );
}

