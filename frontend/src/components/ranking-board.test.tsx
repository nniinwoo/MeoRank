import { render, screen, waitFor } from "@testing-library/react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { RankingBoard } from "@/components/ranking-board";
import { fetchRankings } from "@/lib/api";
import { createDemoResponse } from "@/lib/mock-data";

vi.mock("next/image", () => ({
  default: () => null,
}));

vi.mock("@/lib/api", () => ({
  fetchRankings: vi.fn(),
}));

const fetchRankingsMock = vi.mocked(fetchRankings);

describe("RankingBoard detail links", () => {
  beforeEach(() => {
    fetchRankingsMock.mockReset();
    fetchRankingsMock.mockResolvedValue(createDemoResponse("daily"));
  });

  it("links each 자세히 보기 control to the dynamic style route", async () => {
    render(<RankingBoard />);

    const detailLink = screen.getByRole("link", { name: "쉐도우펌 자세히 보기" });
    expect(detailLink).toHaveAttribute("href", "/styles/shadow-perm");
  });
  it("DAILY_V2는 검색 관심도 근거를 표시하고 블로그·감정 지표를 숨긴다", async () => {
    const response = createDemoResponse("daily");
    fetchRankingsMock.mockResolvedValue({
      ...response,
      scoringVersion: "DAILY_V2",
      isDemo: false,
      rankings: response.rankings.map((ranking, index) => ({
        ...ranking,
        mentionCount: null,
        positiveRatio: null,
        trendInterest: 90 - index * 10,
        trendGrowthRate: index === 0 ? 12.5 : -3.2,
      })),
    });

    render(<RankingBoard />);

    expect(await screen.findAllByText(/블로그·감정 미반영/)).toHaveLength(5);
    expect(screen.getByRole("heading", { name: "검색 관심도 1위, 쉐도우펌" }))
      .toBeInTheDocument();
    expect(screen.getByText(/관심도는 실제 검색 횟수가 아닌/)).toBeInTheDocument();
    expect(screen.getByText(/AI 참고 자료이며 실제 시술 결과와 다를 수 있습니다/))
      .toBeInTheDocument();
    expect(screen.getByText(/네이버 검색 관심도로 생성한 DAILY_V2/))
      .toBeInTheDocument();
    await waitFor(() => {
      expect(screen.queryByText(/저장 지표 · 긍정/)).not.toBeInTheDocument();
    });
  });
});
