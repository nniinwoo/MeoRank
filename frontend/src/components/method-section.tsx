const steps = [
  { number: "01", title: "관심도 수집", text: "공식 API에서 스타일별 검색 추이와 공개 언급량을 모아요." },
  { number: "02", title: "반응 분석", text: "중복과 광고를 거르고 스타일 결과에 대한 긍정·부정을 구분해요." },
  { number: "03", title: "투명한 랭킹", text: "관심도, 상승률, 만족도를 정해진 비율로 합산해 순위를 만들어요." },
];

export function MethodSection() {
  return (
    <section className="method-section" id="method">
      <div className="method-intro">
        <span className="section-kicker light">HOW IT WORKS</span>
        <h2>느낌이 아니라,<br />근거로 고르는 머리</h2>
        <p>머랭은 광고 순위가 아닙니다. 데이터 출처와 기간, 계산 기준을 숨기지 않아요.</p>
        <a href="#ranking">자세한 산정 기준 <span>↗</span></a>
      </div>
      <div className="method-steps">
        {steps.map((step) => (
          <article key={step.number}>
            <span>{step.number}</span>
            <div><h3>{step.title}</h3><p>{step.text}</p></div>
          </article>
        ))}
      </div>
    </section>
  );
}

