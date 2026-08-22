import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { KeywordInspectionPanel } from "@/components/keyword-inspection-panel";
import type { KeywordCollectionInspectionResponse } from "@/lib/keyword-types";

const data: KeywordCollectionInspectionResponse = {
  keywordGroupCount: 3,
  totalBlogResultCount: 2,
  totalTrendPointCount: 6,
  latestBlogRun: {
    runId: 11, runKey: "naver-keyword-blog-2026-08-21", status: "COMPLETED",
    windowStart: "2026-08-01T00:00:00+09:00", windowEnd: "2026-08-22T00:00:00+09:00",
    fetchedCount: 4, insertedCount: 2, duplicateCount: 2,
    startedAt: "2026-08-21T22:00:00+09:00", finishedAt: "2026-08-21T22:00:05+09:00",
  },
  latestTrendRun: {
    runId: 12, runKey: "naver-search-trend-2026-08-21", status: "COMPLETED",
    windowStart: "2026-07-01T00:00:00+09:00", windowEnd: "2026-08-22T00:00:00+09:00",
    fetchedCount: 6, insertedCount: 6, duplicateCount: 0,
    startedAt: "2026-08-21T22:00:05+09:00", finishedAt: "2026-08-21T22:00:07+09:00",
  },
  keywordGroups: [
    {
      groupKey: "hair-style", displayName: "헤어스타일", audience: "COMMON",
      purpose: "DISCOVERY", styleSlug: null, anchor: true, blogResultCount: 1,
      keywords: ["헤어스타일", "머리스타일"],
    },
    {
      groupKey: "shadow-perm", displayName: "쉐도우펌", audience: "MALE",
      purpose: "STYLE", styleSlug: "shadow-perm", anchor: false, blogResultCount: 1,
      keywords: ["쉐도우펌", "쉐도우 펌"],
    },
    {
      groupKey: "layered-cut", displayName: "레이어드컷", audience: "FEMALE",
      purpose: "STYLE", styleSlug: "layered-cut", anchor: false, blogResultCount: 0,
      keywords: ["레이어드컷", "레이어드 컷"],
    },
  ],
  trends: [
    {
      groupKey: "hair-style", groupName: "헤어스타일", audience: "COMMON",
      purpose: "DISCOVERY", latestPeriod: "2026-08-21", latestRatio: 100,
      currentMonthAverage: 100, previousComparableAverage: 100, growthRate: 0,
    },
    {
      groupKey: "shadow-perm", groupName: "쉐도우펌", audience: "MALE",
      purpose: "STYLE", latestPeriod: "2026-08-21", latestRatio: 52,
      currentMonthAverage: 48, previousComparableAverage: 40, growthRate: 20,
    },
    {
      groupKey: "layered-cut", groupName: "레이어드컷", audience: "FEMALE",
      purpose: "STYLE", latestPeriod: null, latestRatio: null,
      currentMonthAverage: null, previousComparableAverage: null, growthRate: null,
    },
  ],
  blogResults: [
    {
      id: 1, groupKey: "hair-style", groupName: "헤어스타일", audience: "COMMON",
      purpose: "DISCOVERY", matchedKeyword: "헤어스타일", publishedOn: "2026-08-21",
      contentText: "공통 키워드 검색 결과",
      sourceUrl: "https://blog.naver.com/example/common",
    },
    {
      id: 2, groupKey: "shadow-perm", groupName: "쉐도우펌", audience: "MALE",
      purpose: "STYLE", matchedKeyword: "쉐도우 펌", publishedOn: "2026-08-21",
      contentText: "남성 스타일 검색 결과",
      sourceUrl: "https://blog.naver.com/example/male",
    },
  ],
};

describe("KeywordInspectionPanel", () => {
  it("filters keyword cards and source results by audience and purpose", async () => {
    const user = userEvent.setup();
    render(<KeywordInspectionPanel data={data} />);

    expect(screen.getByRole("heading", { name: /랭킹에 쓰는 데이터를.*바로 확인해요/ }))
      .toBeInTheDocument();
    expect(screen.getByRole("heading", { name: "키워드 블로그 수집" }))
      .toBeInTheDocument();
    expect(screen.getByRole("heading", { name: "검색어 트렌드 수집" }))
      .toBeInTheDocument();
    expect(screen.getByText("naver-keyword-blog-2026-08-21")).toBeInTheDocument();
    expect(screen.getByText("naver-search-trend-2026-08-21")).toBeInTheDocument();
    expect(screen.getAllByText("이번 달 평균 관심도")).toHaveLength(3);
    expect(screen.getByText("+20.0%")).toBeInTheDocument();
    expect(screen.getByText("가격용 키워드도 평균 가격이 아니라", { exact: false }))
      .toBeInTheDocument();

    await user.selectOptions(screen.getByLabelText("대상"), "MALE");
    await user.selectOptions(screen.getByLabelText("용도"), "STYLE");

    expect(screen.getByRole("heading", { name: "쉐도우펌" })).toBeInTheDocument();
    expect(screen.queryByRole("heading", { name: "레이어드컷" }))
      .not.toBeInTheDocument();
    expect(screen.getByText("남성 스타일 검색 결과")).toBeInTheDocument();
    expect(screen.queryByText("공통 키워드 검색 결과")).not.toBeInTheDocument();
  });
});
