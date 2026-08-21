import { Header } from "@/components/header";

export default function StyleDetailLoading() {
  return (
    <main className="detail-page">
      <Header />
      <section className="detail-section" aria-busy="true">
        <div className="detail-state-card" role="status">
          <span className="loading-dot" aria-hidden="true" />
          <strong>헤어스타일 정보를 불러오고 있어요.</strong>
          <p>이미지와 손질 정보를 준비하고 있습니다.</p>
        </div>
      </section>
    </main>
  );
}
