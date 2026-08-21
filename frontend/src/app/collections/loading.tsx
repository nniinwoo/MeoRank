import { Header } from "@/components/header";

export default function CollectionsLoading() {
  return (
    <main className="collection-page">
      <Header />
      <section className="collection-section" aria-busy="true">
        <div className="detail-state-card" role="status">
          <span className="loading-dot" aria-hidden="true" />
          <strong>수집 데이터를 불러오고 있어요.</strong>
          <p>최근 실행 기록과 저장된 제목·요약을 확인하고 있습니다.</p>
        </div>
      </section>
    </main>
  );
}
