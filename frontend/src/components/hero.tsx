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
        <div className="eyebrow"><span /> 데모로 먼저 만나는 헤어 트렌드</div>
        <h1>
          오늘 미용실 간다면,
          <br />무슨 머리 <em>할랭?</em>
        </h1>
        <p>
          현재는 예시 스타일과 저장된 랭킹 스냅샷으로 화면을 체험하고,
          검색과 필터로 원하는 스타일을 살펴볼 수 있어요.
        </p>
        <div className="hero-actions">
          <a className="primary-button" href="#ranking">데모 랭킹 보기 <ArrowIcon /></a>
          <a className="text-button" href="#method">목표 산정 방식</a>
        </div>
        <div className="hero-proof" aria-label="현재 데모 데이터 상태">
          <div><strong>5개</strong><span>예시 스타일</span></div>
          <div><strong>시드</strong><span>예시 언급 지표</span></div>
          <div><strong>수동</strong><span>자동 갱신 없음</span></div>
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
