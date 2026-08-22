import type { CollectionRunSummary } from "./types";

export type KeywordAudience = "COMMON" | "MALE" | "FEMALE";
export type KeywordPurpose = "DISCOVERY" | "STYLE" | "PRICE";

export type KeywordGroupSummary = {
  groupKey: string;
  displayName: string;
  audience: KeywordAudience;
  purpose: KeywordPurpose;
  styleSlug: string | null;
  anchor: boolean;
  blogResultCount: number;
  keywords: string[];
};

export type KeywordBlogResult = {
  id: number;
  groupKey: string;
  groupName: string;
  audience: KeywordAudience;
  purpose: KeywordPurpose;
  matchedKeyword: string;
  publishedOn: string;
  contentText: string;
  sourceUrl: string;
};

export type SearchTrendSummary = {
  groupKey: string;
  groupName: string;
  audience: KeywordAudience;
  purpose: KeywordPurpose;
  latestPeriod: string | null;
  latestRatio: number | null;
  currentMonthAverage: number | null;
  previousComparableAverage: number | null;
  growthRate: number | null;
};

export type KeywordCollectionInspectionResponse = {
  keywordGroupCount: number;
  totalBlogResultCount: number;
  totalTrendPointCount: number;
  latestBlogRun: CollectionRunSummary | null;
  latestTrendRun: CollectionRunSummary | null;
  keywordGroups: KeywordGroupSummary[];
  blogResults: KeywordBlogResult[];
  trends: SearchTrendSummary[];
};
