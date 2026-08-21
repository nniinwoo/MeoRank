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
          <p>데이터로 고르는 오늘의 머리.</p>
        </div>
        <p>랭킹은 검색 관심도와 공개 데이터를 바탕으로 한 참고 정보입니다.</p>
      </footer>
    </main>
  );
}

