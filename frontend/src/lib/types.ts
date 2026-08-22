export type RankingPeriod = "daily" | "weekly" | "monthly";

export type HairStyle = {
  id: number;
  slug: string;
  name: string;
  category: string;
  lengthType: string;
  description: string;
  maintenanceLevel: string;
  tone: string;
  tags: string[];
};

export type StyleFilters = {
  query?: string;
  category?: string;
  lengthType?: string;
};

export type HairRanking = {
  styleId: number;
  slug: string;
  name: string;
  category: string;
  lengthType: string;
  description: string;
  maintenanceLevel: string;
  rank: number;
  score: number;
  rankChange: number;
  mentionCount: number | null;
  positiveRatio: number | null;
  trendInterest: number | null;
  trendGrowthRate: number | null;
  tone: string;
  tags: string[];
};

export type RankingResponse = {
  period: RankingPeriod;
  snapshotDate: string;
  scoringVersion: string;
  generatedAt: string;
  isDemo: boolean;
  rankings: HairRanking[];
};

export type CollectionRunSummary = {
  runId: number;
  runKey: string;
  status: "RUNNING" | "COMPLETED" | "FAILED";
  windowStart: string;
  windowEnd: string;
  fetchedCount: number;
  insertedCount: number;
  duplicateCount: number;
  startedAt: string;
  finishedAt: string | null;
};

export type CollectedObservation = {
  id: number;
  styleSlug: string;
  styleName: string;
  observedAt: string;
  contentText: string;
  sourceUrl: string | null;
  engagementCount: number;
  sentiment: "POSITIVE" | "NEUTRAL" | "NEGATIVE" | "UNKNOWN";
  createdAt: string;
};

export type CollectionInspectionResponse = {
  sourceKey: string;
  sourceName: string;
  totalObservationCount: number;
  latestRun: CollectionRunSummary | null;
  observations: CollectedObservation[];
};
