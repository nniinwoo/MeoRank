const steps = [
  {
    number: "01",
    title: "관심도 수집",
    text: "현재 네이버 검색어 트렌드의 상대 관심도를 저장하고 등록된 스타일끼리 비교해요.",
  },
  {
    number: "02",
    title: "일간 점수 생성",
    text: "이번 달 관심도 80점과 전월 같은 기간 대비 변화 20점을 합쳐 DAILY_V2를 만들어요.",
  },
  {
    number: "03",
    title: "품질 보강",
    text: "블로그 중복·광고 제거와 감정 분석, 자동 일정, 주간·월간 랭킹은 다음 목표예요.",
  },
];

export function MethodSection() {
  return (
    <section className="method-section" id="method">
      <div className="method-intro">
        <span className="section-kicker light">METHOD · 현재와 다음 단계</span>
        <h2>느낌이 아니라,<br />근거로 고르는 머리</h2>
        <p>
          검색어 트렌드 수집을 켜면 저장된 관심도로 일간 랭킹을 만들어요.
          수집 전에는 데모 시드를, API 장애 시에는 프런트엔드 대체 데이터를 보여줍니다.
        </p>
        <a href="#ranking">현재 랭킹 보기 <span>↗</span></a>
      </div>
      <div className="method-steps">
        {steps.map((step) => (
          <article key={step.number}>
            <span>{step.number}</span>
            <div><h3>{step.title} <small>{step.number === "03" ? "목표" : "구현"}</small></h3><p>{step.text}</p></div>
          </article>
        ))}
      </div>
    </section>
  );
}
