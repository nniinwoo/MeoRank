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

      <div className="hero-visual" aria-label="데모 헤어스타일 미리보기">
        <div className="orbit orbit-one" />
        <div className="orbit orbit-two" />
        <div className="hero-card hero-card-back">
          <span>NEW</span>
          <div className="mascot-frame">
            <Image
              className="mascot-photo"
              src="/images/brand/meorangi-mascot.png"
              alt="팔과 다리로 인사하는 머랭쿠키 마스코트 머랭이"
              fill
              sizes="130px"
            />
          </div>
          <strong>머랭이</strong>
          <small>HELLO!</small>
        </div>
        <div className="hero-card hero-card-main">
          <div className="card-badge">AI 이미지 · 데모 스타일</div>
          <div className="portrait-frame">
            <Image
              className="hero-hair-photo"
              src="/images/hairstyles/shadow-perm.png"
              alt="쉐도우펌 헤어스타일 예시"
              fill
              sizes="300px"
              preload
            />
            <div className="spark spark-one">✦</div>
            <div className="spark spark-two">✦</div>
          </div>
          <div className="hero-card-info">
            <div><span>01</span><strong>쉐도우펌</strong></div>
            <p>자연스러운 볼륨 · 손질 보통</p>
          </div>
        </div>
        <div className="float-pill float-pill-left"><b>92.8</b><span>예시 트렌드 점수</span></div>
        <div className="float-pill float-pill-right"><b>87%</b><span>예시 긍정 지표</span></div>
      </div>
    </section>
  );
}
