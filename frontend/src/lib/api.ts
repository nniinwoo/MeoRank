import { createDemoResponse } from "./mock-data";
import type { RankingPeriod, RankingResponse } from "./types";

const API_BASE_URL = process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080";

export async function fetchRankings(period: RankingPeriod): Promise<RankingResponse> {
  try {
    const response = await fetch(`${API_BASE_URL}/api/rankings?period=${period}`, {
      signal: AbortSignal.timeout(4000),
    });
    if (!response.ok) {
      throw new Error(`Ranking API returned ${response.status}`);
    }
    return (await response.json()) as RankingResponse;
  } catch {
    return createDemoResponse(period);
  }
}

