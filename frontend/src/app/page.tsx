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
          <p>데모 데이터로 먼저 살펴보는 오늘의 머리.</p>
        </div>
        <p>현재 랭킹은 데모 시드 또는 프런트엔드 대체 데이터이며 실제 수집 결과가 아닙니다.</p>
      </footer>
    </main>
  );
}
