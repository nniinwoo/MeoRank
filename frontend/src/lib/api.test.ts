import { afterEach, describe, expect, it, vi } from "vitest";
import { fetchStyles } from "@/lib/api";

describe("fetchStyles", () => {
  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it("sends query, category, and lengthType together", async () => {
    const fetchMock = vi.fn().mockResolvedValue({
      ok: true,
      json: async () => [],
    });
    vi.stubGlobal("fetch", fetchMock);

    await fetchStyles({
      query: " 볼륨 ",
      category: "펌",
      lengthType: "미디엄",
    });

    const requestUrl = new URL(String(fetchMock.mock.calls[0][0]));
    expect(requestUrl.pathname).toBe("/api/styles");
    expect(requestUrl.searchParams.get("query")).toBe("볼륨");
    expect(requestUrl.searchParams.get("category")).toBe("펌");
    expect(requestUrl.searchParams.get("lengthType")).toBe("미디엄");
  });

  it("throws when the style API responds with an error", async () => {
    vi.stubGlobal("fetch", vi.fn().mockResolvedValue({ ok: false, status: 500 }));

    await expect(fetchStyles()).rejects.toThrow("Style API returned 500");
  });
});
