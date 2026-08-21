import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";

import { Hero } from "./hero";

describe("Hero", () => {
  it("헤어스타일 카드 없이 머랭이만 보여준다", () => {
    render(<Hero />);

    expect(
      screen.getByRole("img", {
        name: "팔과 다리로 인사하는 머랭쿠키 마스코트 머랭이",
      }),
    ).toBeInTheDocument();
    expect(screen.queryByText("쉐도우펌")).not.toBeInTheDocument();
    expect(screen.queryByText("92.8")).not.toBeInTheDocument();
    expect(screen.queryByText("87%")).not.toBeInTheDocument();
  });
});
