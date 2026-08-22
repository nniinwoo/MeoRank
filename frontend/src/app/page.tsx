import { Header } from "@/components/header";
import { Hero } from "@/components/hero";
import { MethodSection } from "@/components/method-section";
import { RankingBoard } from "@/components/ranking-board";
import { StyleCatalog } from "@/components/style-catalog";

export default function Home() {
  return (
    <main>
      <Header />
      <Hero />
      <RankingBoard />
      <StyleCatalog />
      <MethodSection />
      <footer className="site-footer">
        <div>
          <strong>머랭</strong>
          <p>검색 관심도 근거와 AI 참고 이미지로 살펴보는 오늘의 머리.</p>
        </div>
        <p>일간 DAILY_V2는 저장된 검색 관심도 기반이며, 주간·월간과 API 장애 대체 화면은 데모입니다.</p>
      </footer>
    </main>
  );
}
