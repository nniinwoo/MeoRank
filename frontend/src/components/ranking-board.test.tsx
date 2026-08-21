import { render, screen } from "@testing-library/react";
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
});
