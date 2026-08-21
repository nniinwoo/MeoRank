"use client";

import { useRouter } from "next/navigation";

export function BackButton({ className = "detail-back-button" }: { className?: string }) {
  const router = useRouter();

  return (
    <button type="button" className={className} onClick={() => router.back()}>
      <span aria-hidden="true">←</span>
      뒤로 가기
    </button>
  );
}
