import { render, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import CollectionsError from "@/app/collections/error";
import CollectionsLoading from "@/app/collections/loading";
import { CollectionDashboard } from "@/components/collection-dashboard";
import { Header } from "@/components/header";
import type { CollectionInspectionResponse } from "@/lib/types";

const inspection: CollectionInspectionResponse = {
  sourceKey: "naver-blog",
  sourceName: "네이버 블로그 검색",
  totalObservationCount: 305,
  latestRun: {
    runId: 1,
    runKey: "naver-blog-daily-2026-08-21",
    status: "COMPLETED",
    windowStart: "2026-08-21T00:00:00+09:00",
    windowEnd: "2026-08-22T00:00:00+09:00",
    fetchedCount: 307,
    insertedCount: 305,
    duplicateCount: 2,
    startedAt: "2026-08-21T22:42:20+09:00",
    finishedAt: "2026-08-21T22:42:25+09:00",
  },
  observations: [
    {
      id: 10,
      styleSlug: "shadow-perm",
      styleName: "쉐도우펌",
      observedAt: "2026-08-21T11:00:00+09:00",
      contentText: "쉐도우펌 검색 결과 제목과 요약",
      sourceUrl: "https://blog.naver.com/example/10",
      engagementCount: 0,
      sentiment: "UNKNOWN",
      createdAt: "2026-08-21T22:42:25+09:00",
    },
  ],
};

describe("collection inspection screens", () => {
  it("does not expose the local inspector in the global navigation", () => {
    render(<Header />);

    expect(screen.queryByRole("link", { name: "수집 현황" })).not.toBeInTheDocument();
  });

  it("shows the latest run and stored observation without implying analysis", () => {
    render(<CollectionDashboard data={inspection} />);

    expect(
      screen.getByRole("heading", { name: /스타일별 직접 관측은.*선택 기능이에요/ }),
    ).toBeInTheDocument();
    expect(screen.getByText("선택형 observations")).toBeInTheDocument();
    expect(screen.getAllByText("305")).not.toHaveLength(0);

    const run = screen.getByRole("heading", { name: "최근 수집 실행" }).closest("section");
    expect(run).not.toBeNull();
    expect(within(run!).getByText("307")).toBeInTheDocument();
    expect(within(run!).getByText("2")).toBeInTheDocument();
    expect(within(run!).getByText("수집 완료")).toBeInTheDocument();

    expect(screen.getByText("쉐도우펌 검색 결과 제목과 요약")).toBeInTheDocument();
    expect(screen.getByText("감정 미분석")).toBeInTheDocument();
    expect(screen.getByText("반응 수 미제공")).toBeInTheDocument();
    expect(screen.getByText("DAILY_V2 랭킹에는 사용하지 않으므로", {
      exact: false,
    })).toBeInTheDocument();

    const sourceLink = screen.getByRole("link", {
      name: "쉐도우펌 네이버 블로그 원문 새 창에서 보기",
    });
    expect(sourceLink).toHaveAttribute("href", "https://blog.naver.com/example/10");
    expect(sourceLink).toHaveAttribute("target", "_blank");
  });

  it("encodes the style slug in observation detail links", () => {
    render(
      <CollectionDashboard
        data={{
          ...inspection,
          observations: [
            {
              ...inspection.observations[0],
              styleSlug: "쉐도우 펌",
            },
          ],
        }}
      />,
    );

    expect(screen.getByRole("link", { name: "쉐도우펌" })).toHaveAttribute(
      "href",
      "/styles/%EC%89%90%EB%8F%84%EC%9A%B0%20%ED%8E%8C",
    );
  });

  it("shows an empty state before the first collection", () => {
    render(
      <CollectionDashboard
        data={{
          ...inspection,
          totalObservationCount: 0,
          latestRun: null,
          observations: [],
        }}
      />,
    );

    expect(screen.getByText("선택형 수집을 실행하지 않았어요.")).toBeInTheDocument();
    expect(screen.getByText("선택형 관측 데이터가 없어요.")).toBeInTheDocument();
  });

  it("shows an accessible loading state", () => {
    render(<CollectionsLoading />);

    expect(screen.getByRole("status")).toHaveTextContent(
      "수집 데이터를 불러오고 있어요.",
    );
  });

  it("shows a recoverable API error", async () => {
    const user = userEvent.setup();
    const reset = vi.fn();
    render(<CollectionsError error={new Error("offline")} reset={reset} />);

    expect(screen.getByRole("alert")).toHaveTextContent(
      "수집 데이터를 불러오지 못했어요.",
    );
    await user.click(screen.getByRole("button", { name: "다시 시도" }));
    expect(reset).toHaveBeenCalledOnce();
  });
});
