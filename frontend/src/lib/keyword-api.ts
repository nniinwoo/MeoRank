import { ApiResponseError } from "./api";
import type { KeywordCollectionInspectionResponse } from "./keyword-types";

const API_BASE_URL = process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080";

export async function fetchKeywordCollectionInspection(
  limit = 50,
): Promise<KeywordCollectionInspectionResponse> {
  const response = await fetch(
    `${API_BASE_URL}/api/collections/naver-keywords?limit=${limit}`,
    {
      cache: "no-store",
      signal: AbortSignal.timeout(4000),
    },
  );

  if (!response.ok) {
    throw new ApiResponseError(
      `Keyword collection API returned ${response.status}`,
      response.status,
    );
  }
  return (await response.json()) as KeywordCollectionInspectionResponse;
}
