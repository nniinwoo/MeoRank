"use client";

import Link from "next/link";
import { BackButton } from "@/components/back-button";
import { Header } from "@/components/header";

export default function StyleDetailError({
  reset,
}: {
  error: Error & { digest?: string };
  reset: () => void;
}) {
  return (
    <main className="detail-page">
      <Header />
      <section className="detail-section">
        <div className="detail-state-card detail-error" role="alert">
          <span className="detail-status-code">ERROR</span>
          <h1>스타일 정보를 불러오지 못했어요.</h1>
          <p>백엔드가 실행 중인지 확인한 뒤 다시 시도해 주세요.</p>
          <div className="detail-state-actions">
            <button type="button" onClick={reset}>다시 시도</button>
            <BackButton />
            <Link href="/#styles">스타일 목록으로 이동</Link>
          </div>
        </div>
      </section>
    </main>
  );
}
