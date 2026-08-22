import { render, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";
import StyleDetailError from "@/app/styles/[slug]/error";
import StyleDetailLoading from "@/app/styles/[slug]/loading";
import StyleDetailNotFound from "@/app/styles/[slug]/not-found";
import { StyleDetailView } from "@/components/style-detail";
import type { HairStyle } from "@/lib/types";

const { backMock } = vi.hoisted(() => ({ backMock: vi.fn() }));

vi.mock("next/navigation", () => ({
  useRouter: () => ({ back: backMock }),
}));

vi.mock("next/image", () => ({
  default: ({ alt, preload }: { alt: string; preload?: boolean }) => (
    <span role="img" aria-label={alt} data-preload={String(preload)} />
  ),
}));

const style: HairStyle = {
  id: 1,
  slug: "shadow-perm",
  name: "쉐도우펌",
  category: "펌",
  lengthType: "숏",
  description: "부드러운 볼륨이 이어지는 남성 펌",
  maintenanceLevel: "보통",
  tone: "plum",
  tags: ["볼륨", "자연스러움"],
};

describe("style detail screens", () => {
  beforeEach(() => {
    backMock.mockReset();
  });

  it("shows the complete style information and navigation", async () => {
    const user = userEvent.setup();
    render(<StyleDetailView style={style} />);

    expect(screen.getByRole("heading", { name: "쉐도우펌", level: 1 })).toBeInTheDocument();
    expect(screen.getByText(style.description)).toBeInTheDocument();
    expect(screen.getByText("손질 난이도")).toBeInTheDocument();
    expect(screen.getByText("보통")).toBeInTheDocument();
    expect(screen.getByRole("img", { name: "쉐도우펌 헤어스타일 AI 예시 이미지" }))
      .toHaveAttribute("data-preload", "true");
    expect(screen.getByText("생성형 AI로 만든 예시 이미지로", { exact: false })).toBeInTheDocument();

    const tags = screen.getByRole("list", { name: "스타일 태그" });
    expect(within(tags).getByText("#볼륨")).toBeInTheDocument();
    expect(within(tags).getByText("#자연스러움")).toBeInTheDocument();

    const backButton = screen.getByRole("button", { name: "뒤로 가기" });
    const listLink = screen.getByRole("link", { name: "스타일 목록으로 이동" });
    expect(listLink).toHaveAttribute("href", "/#styles");

    await user.tab();
    expect(backButton).toHaveFocus();
    await user.keyboard("{Enter}");
    expect(backMock).toHaveBeenCalledOnce();
    await user.tab();
    expect(listLink).toHaveFocus();
  });

  it("shows an accessible loading state", () => {
    render(<StyleDetailLoading />);

    expect(screen.getByRole("status")).toHaveTextContent("헤어스타일 정보를 불러오고 있어요.");
  });

  it("shows the style 404 state with recovery links", () => {
    render(<StyleDetailNotFound />);

    expect(screen.getByText("404")).toBeInTheDocument();
    expect(screen.getByRole("heading", { name: "스타일을 찾을 수 없어요." })).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "스타일 목록으로 이동" })).toHaveAttribute("href", "/#styles");
  });

  it("shows an API error and retries the route", async () => {
    const user = userEvent.setup();
    const resetMock = vi.fn();

    render(<StyleDetailError error={new Error("API unavailable")} reset={resetMock} />);

    expect(screen.getByRole("alert")).toHaveTextContent("스타일 정보를 불러오지 못했어요.");
    await user.click(screen.getByRole("button", { name: "다시 시도" }));
    expect(resetMock).toHaveBeenCalledOnce();
  });
});
