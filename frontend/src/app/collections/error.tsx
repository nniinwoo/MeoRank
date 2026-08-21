"use client";

import Link from "next/link";
import { Header } from "@/components/header";

export default function CollectionsError({
  reset,
}: {
  error: Error & { digest?: string };
  reset: () => void;
}) {
  return (
    <main className="collection-page">
      <Header />
      <section className="collection-section">
        <div className="detail-state-card detail-error" role="alert">
          <span className="detail-status-code">LOCAL API ERROR</span>
          <h1>수집 데이터를 불러오지 못했어요.</h1>
          <p>
            새 코드로 백엔드를 다시 실행했는지 확인한 뒤 다시 시도해 주세요.
            운영 환경에서는 이 개발용 조회 기능이 기본적으로 꺼져 있습니다.
          </p>
          <div className="detail-state-actions">
            <button type="button" onClick={reset}>다시 시도</button>
            <Link href="/">메인으로 이동</Link>
          </div>
        </div>
      </section>
    </main>
  );
}
