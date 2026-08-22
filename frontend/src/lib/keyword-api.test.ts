import { afterEach, describe, expect, it, vi } from "vitest";
import { fetchKeywordCollectionInspection } from "@/lib/keyword-api";

describe("keyword collection API", () => {
  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it("fetches inspection data without caching", async () => {
    const inspection = { keywordGroupCount: 39 };
    const fetchMock = vi.fn().mockResolvedValue({
      ok: true,
      json: async () => inspection,
    });
    vi.stubGlobal("fetch", fetchMock);

    await expect(fetchKeywordCollectionInspection(25)).resolves.toEqual(inspection);
    expect(fetchMock).toHaveBeenCalledWith(
      "http://localhost:8080/api/collections/naver-keywords?limit=25",
      expect.objectContaining({ cache: "no-store" }),
    );
  });
});
