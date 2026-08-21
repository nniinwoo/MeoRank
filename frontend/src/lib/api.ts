import { createDemoResponse } from "./mock-data";
import type {
  CollectionInspectionResponse,
  HairStyle,
  RankingPeriod,
  RankingResponse,
  StyleFilters,
} from "./types";

const API_BASE_URL = process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080";

export class ApiResponseError extends Error {
  constructor(
    message: string,
    public readonly status: number,
  ) {
    super(message);
    this.name = "ApiResponseError";
  }
}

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

export async function fetchStyles(filters: StyleFilters = {}): Promise<HairStyle[]> {
  const params = new URLSearchParams();

  if (filters.query?.trim()) {
    params.set("query", filters.query.trim());
  }
  if (filters.category) {
    params.set("category", filters.category);
  }
  if (filters.lengthType) {
    params.set("lengthType", filters.lengthType);
  }

  const queryString = params.toString();
  const response = await fetch(
    `${API_BASE_URL}/api/styles${queryString ? `?${queryString}` : ""}`,
    { signal: AbortSignal.timeout(4000) },
  );

  if (!response.ok) {
    throw new ApiResponseError(`Style API returned ${response.status}`, response.status);
  }

  return (await response.json()) as HairStyle[];
}

export async function fetchStyleBySlug(slug: string): Promise<HairStyle> {
  const response = await fetch(
    `${API_BASE_URL}/api/styles/${encodeURIComponent(slug)}`,
    {
      cache: "no-store",
      signal: AbortSignal.timeout(4000),
    },
  );

  if (!response.ok) {
    throw new ApiResponseError(`Style detail API returned ${response.status}`, response.status);
  }

  return (await response.json()) as HairStyle;
}

export async function fetchNaverCollectionInspection(
  limit = 50,
): Promise<CollectionInspectionResponse> {
  const response = await fetch(
    `${API_BASE_URL}/api/collections/naver-blog?limit=${limit}`,
    {
      cache: "no-store",
      signal: AbortSignal.timeout(4000),
    },
  );

  if (!response.ok) {
    throw new ApiResponseError(`Collection API returned ${response.status}`, response.status);
  }

  return (await response.json()) as CollectionInspectionResponse;
}
