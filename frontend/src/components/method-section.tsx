const steps = [
  {
    number: "01",
    title: "관심도 수집",
    text: "향후 사용 허가를 받은 공식 API에서 검색 추이와 공개 언급량을 수집할 계획이에요.",
  },
  {
    number: "02",
    title: "반응 분석",
    text: "향후 중복과 광고를 정리하고 긍정·중립·부정을 분석하는 배치를 만들 계획이에요.",
  },
  {
    number: "03",
    title: "실제 랭킹 생성",
    text: "검증된 지표의 계산 근거를 공개하고 일간·주간·월간 스냅샷으로 제공하는 것이 목표예요.",
  },
];

export function MethodSection() {
  return (
    <section className="method-section" id="method">
      <div className="method-intro">
        <span className="section-kicker light">TARGET · 목표 기능</span>
        <h2>느낌이 아니라,<br />근거로 고르는 머리</h2>
        <p>
          아래 내용은 아직 구현되지 않은 목표 산정 방식입니다.
          현재 화면은 데모 시드와 프런트엔드 대체 데이터를 사용합니다.
        </p>
        <a href="#ranking">현재 데모 랭킹 보기 <span>↗</span></a>
      </div>
      <div className="method-steps">
        {steps.map((step) => (
          <article key={step.number}>
            <span>{step.number}</span>
            <div><h3>{step.title} <small>목표</small></h3><p>{step.text}</p></div>
          </article>
        ))}
      </div>
    </section>
  );
}
