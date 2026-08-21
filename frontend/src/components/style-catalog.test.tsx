import { render, screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { StyleCatalog } from "@/components/style-catalog";
import { fetchStyles } from "@/lib/api";
import type { HairStyle, StyleFilters } from "@/lib/types";

vi.mock("next/image", () => ({
  default: () => null,
}));

vi.mock("@/lib/api", () => ({
  fetchStyles: vi.fn(),
}));

const styles: HairStyle[] = [
  {
    id: 1,
    slug: "shadow-perm",
    name: "쉐도우펌",
    category: "펌",
    lengthType: "숏",
    description: "자연스러운 볼륨 펌",
    maintenanceLevel: "보통",
    tone: "plum",
    tags: ["볼륨", "자연스러움"],
  },
  {
    id: 2,
    slug: "layered-cut",
    name: "레이어드컷",
    category: "커트",
    lengthType: "롱",
    description: "움직임이 있는 롱 커트",
    maintenanceLevel: "쉬움",
    tone: "coral",
    tags: ["가벼움", "얼굴선"],
  },
  {
    id: 3,
    slug: "build-perm",
    name: "빌드펌",
    category: "펌",
    lengthType: "미디엄",
    description: "볼륨을 쌓아 올린 펌",
    maintenanceLevel: "보통",
    tone: "sage",
    tags: ["여신머리", "볼륨"],
  },
  {
    id: 4,
    slug: "comma-hair",
    name: "콤마헤어",
    category: "스타일링",
    lengthType: "숏",
    description: "앞머리를 쉼표처럼 말아 만든 스타일",
    maintenanceLevel: "어려움",
    tone: "blue",
    tags: ["앞머리", "깔끔함"],
  },
];

const fetchStylesMock = vi.mocked(fetchStyles);

function filterStyles(filters: StyleFilters = {}) {
  const query = filters.query?.toLowerCase();

  return styles.filter((style) => {
    const matchesQuery = !query
      || style.name.toLowerCase().includes(query)
      || style.tags.some((tag) => tag.toLowerCase().includes(query));
    const matchesCategory = !filters.category || style.category === filters.category;
    const matchesLength = !filters.lengthType || style.lengthType === filters.lengthType;

    return matchesQuery && matchesCategory && matchesLength;
  });
}

describe("StyleCatalog", () => {
  beforeEach(() => {
    fetchStylesMock.mockReset();
    fetchStylesMock.mockImplementation(async (filters) => filterStyles(filters));
  });

  it("loads styles from the API", async () => {
    render(<StyleCatalog />);

    expect(screen.getByRole("status")).toHaveTextContent("조건에 맞는 스타일을 찾고 있어요.");
    expect(await screen.findByText("쉐도우펌")).toBeInTheDocument();
    expect(screen.getByText("4개의 스타일")).toBeInTheDocument();
  });

  it("combines a search query with category and length filters", async () => {
    const user = userEvent.setup();
    render(<StyleCatalog />);
    await screen.findByText("쉐도우펌");

    await user.type(screen.getByRole("searchbox", { name: "스타일 이름 또는 태그 검색" }), "볼륨");
    await user.click(screen.getByRole("button", { name: "검색" }));

    const categoryGroup = screen.getByRole("group", { name: "시술 카테고리" });
    await user.click(within(categoryGroup).getByRole("button", { name: "펌" }));

    const lengthGroup = screen.getByRole("group", { name: "머리 길이" });
    await user.click(within(lengthGroup).getByRole("button", { name: "미디엄" }));

    await waitFor(() => {
      expect(fetchStylesMock).toHaveBeenLastCalledWith({
        query: "볼륨",
        category: "펌",
        lengthType: "미디엄",
      });
    });
    expect(await screen.findByText("빌드펌")).toBeInTheDocument();
    expect(screen.queryByText("쉐도우펌")).not.toBeInTheDocument();
  });

  it("supports keyboard navigation for search and filters", async () => {
    const user = userEvent.setup();
    render(<StyleCatalog />);
    await screen.findByText("쉐도우펌");

    const searchbox = screen.getByRole("searchbox", { name: "스타일 이름 또는 태그 검색" });
    await user.tab();
    expect(searchbox).toHaveFocus();
    await user.type(searchbox, "볼륨");

    await user.tab();
    expect(screen.getByRole("button", { name: "검색" })).toHaveFocus();
    await user.keyboard("{Enter}");

    const categoryGroup = screen.getByRole("group", { name: "시술 카테고리" });
    await user.tab();
    expect(within(categoryGroup).getByRole("button", { name: "전체" })).toHaveFocus();
    await user.tab();
    expect(within(categoryGroup).getByRole("button", { name: "펌" })).toHaveFocus();
    await user.keyboard("{Enter}");

    await waitFor(() => {
      expect(fetchStylesMock).toHaveBeenLastCalledWith({
        query: "볼륨",
        category: "펌",
      });
    });
  });
  it("filters the styling category and links its card to the detail route", async () => {
    const user = userEvent.setup();
    render(<StyleCatalog />);
    await screen.findByText("쉐도우펌");

    const categoryGroup = screen.getByRole("group", { name: "시술 카테고리" });
    await user.click(within(categoryGroup).getByRole("button", { name: "스타일링" }));

    await waitFor(() => {
      expect(fetchStylesMock).toHaveBeenLastCalledWith({ category: "스타일링" });
    });

    const detailLink = await screen.findByRole("link", { name: "콤마헤어 상세 보기" });
    expect(detailLink).toHaveAttribute("href", "/styles/comma-hair");
    expect(screen.queryByText("쉐도우펌")).not.toBeInTheDocument();
  });

  it("shows an empty result state", async () => {
    fetchStylesMock.mockResolvedValueOnce([]);
    render(<StyleCatalog />);

    expect(await screen.findByText("조건에 맞는 스타일이 없어요.")).toBeInTheDocument();
  });

  it("shows an error and retries the request", async () => {
    const user = userEvent.setup();
    fetchStylesMock
      .mockRejectedValueOnce(new Error("API unavailable"))
      .mockResolvedValueOnce(styles);

    render(<StyleCatalog />);

    expect(await screen.findByRole("alert")).toHaveTextContent("스타일을 불러오지 못했어요.");
    await user.click(screen.getByRole("button", { name: "다시 시도" }));

    expect(await screen.findByText("쉐도우펌")).toBeInTheDocument();
    expect(fetchStylesMock).toHaveBeenCalledTimes(2);
  });
});
