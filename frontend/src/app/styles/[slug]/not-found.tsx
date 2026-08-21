import Link from "next/link";
import { BackButton } from "@/components/back-button";
import { Header } from "@/components/header";

export default function StyleDetailNotFound() {
  return (
    <main className="detail-page">
      <Header />
      <section className="detail-section">
        <div className="detail-state-card detail-not-found">
          <span className="detail-status-code">404</span>
          <h1>스타일을 찾을 수 없어요.</h1>
          <p>주소가 잘못되었거나 현재 제공하지 않는 헤어스타일입니다.</p>
          <div className="detail-state-actions">
            <BackButton />
            <Link href="/#styles">스타일 목록으로 이동</Link>
          </div>
        </div>
      </section>
    </main>
  );
}
