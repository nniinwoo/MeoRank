import { afterEach, describe, expect, it, vi } from "vitest";
import { fetchStyleBySlug, fetchStyles } from "@/lib/api";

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

  it("fetches a style detail with an encoded slug", async () => {
    const style = {
      id: 1,
      slug: "쉐도우 펌",
      name: "쉐도우펌",
      category: "펌",
      lengthType: "숏",
      description: "자연스러운 볼륨 펌",
      maintenanceLevel: "보통",
      tone: "plum",
      tags: ["볼륨"],
    };
    const fetchMock = vi.fn().mockResolvedValue({
      ok: true,
      json: async () => style,
    });
    vi.stubGlobal("fetch", fetchMock);

    await expect(fetchStyleBySlug(style.slug)).resolves.toEqual(style);

    const requestUrl = new URL(String(fetchMock.mock.calls[0][0]));
    expect(requestUrl.pathname).toBe("/api/styles/%EC%89%90%EB%8F%84%EC%9A%B0%20%ED%8E%8C");
  });

  it("keeps the 404 status when a style detail does not exist", async () => {
    vi.stubGlobal("fetch", vi.fn().mockResolvedValue({ ok: false, status: 404 }));

    await expect(fetchStyleBySlug("not-a-style")).rejects.toMatchObject({
      status: 404,
      message: "Style detail API returned 404",
    });
  });
});
