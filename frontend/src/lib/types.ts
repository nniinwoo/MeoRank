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
  mentionCount: number;
  positiveRatio: number;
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
