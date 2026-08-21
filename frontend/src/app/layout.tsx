import type { Metadata } from "next";
import { Noto_Sans_KR, Outfit } from "next/font/google";
import "./globals.css";

const notoSansKr = Noto_Sans_KR({
  variable: "--font-noto-sans-kr",
  subsets: ["latin"],
  display: "swap",
});

const outfit = Outfit({
  variable: "--font-outfit",
  subsets: ["latin"],
  display: "swap",
});

export const metadata: Metadata = {
  title: "머랭 | 오늘의 머리랭킹",
  description:
    "미용실 가기 전 확인하는 일간·주간·월간 헤어스타일 트렌드 랭킹",
  metadataBase: new URL("https://meorang.example"),
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return (
    <html lang="ko">
      <body className={`${notoSansKr.variable} ${outfit.variable}`}>{children}</body>
    </html>
  );
}

