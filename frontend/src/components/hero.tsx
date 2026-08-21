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
        <div className="eyebrow"><span /> 매일 새로워지는 헤어 트렌드</div>
        <h1>
          오늘 미용실 간다면,
          <br />무슨 머리 <em>할랭?</em>
        </h1>
        <p>
          검색 관심도와 실제 반응을 모아 지금 가장 뜨는 헤어스타일을
          알기 쉽게 보여드려요.
        </p>
        <div className="hero-actions">
          <a className="primary-button" href="#ranking">오늘의 랭킹 보기 <ArrowIcon /></a>
          <a className="text-button" href="#method">어떻게 계산하나요?</a>
        </div>
        <div className="hero-proof" aria-label="서비스 데이터 현황">
          <div><strong>24</strong><span>분석 스타일</span></div>
          <div><strong>3.8K</strong><span>오늘의 언급</span></div>
          <div><strong>AM 03:00</strong><span>매일 업데이트</span></div>
        </div>
      </div>

      <div className="hero-visual" aria-label="이번 주 급상승 헤어스타일 미리보기">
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
          <div className="card-badge">AI 이미지 · 이번 주 급상승</div>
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
        <div className="float-pill float-pill-left"><b>92.8</b><span>트렌드 점수</span></div>
        <div className="float-pill float-pill-right"><b>87%</b><span>긍정 반응</span></div>
      </div>
    </section>
  );
}

