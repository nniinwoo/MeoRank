import Image from "next/image";

const ArrowIcon = () => (
  <svg viewBox="0 0 20 20" aria-hidden="true">
    <path d="m7 4 6 6-6 6" />
  </svg>
);

export function Hero() {
  return (
    <section className="hero" id="top">
      <div className="hero-copy">
        <div className="eyebrow"><span /> 검색 관심도로 살펴보는 헤어 트렌드</div>
        <h1>
          오늘 미용실 간다면,
          <br />무슨 머리 <em>할랭?</em>
        </h1>
        <p>
          저장된 검색 관심도 랭킹과 등록 스타일을 함께 확인하고,
          검색과 필터로 원하는 스타일을 살펴볼 수 있어요.
        </p>
        <div className="hero-actions">
          <a className="primary-button" href="#ranking">랭킹 보기 <ArrowIcon /></a>
          <a className="text-button" href="#method">산정 방식</a>
        </div>
        <div className="hero-proof" aria-label="현재 데이터 상태">
          <div><strong>5개</strong><span>등록 스타일</span></div>
          <div><strong>트렌드</strong><span>검색 관심도</span></div>
          <div><strong>수동</strong><span>시작 시 수집</span></div>
        </div>
      </div>

      <div className="hero-visual" aria-label="머랭 마스코트 머랭이">
        <div className="orbit orbit-one" />
        <div className="orbit orbit-two" />
        <div className="hero-mascot-stage">
          <div className="hero-mascot-halo" />
          <div className="hero-mascot-frame">
            <Image
              className="mascot-photo"
              src="/images/brand/meorangi-mascot.png"
              alt="팔과 다리로 인사하는 머랭쿠키 마스코트 머랭이"
              fill
              sizes="(max-width: 700px) 280px, 380px"
              preload
            />
          </div>
          <span className="mascot-spark mascot-spark-one" aria-hidden="true">✦</span>
          <span className="mascot-spark mascot-spark-two" aria-hidden="true">✦</span>
        </div>
      </div>
    </section>
  );
}
