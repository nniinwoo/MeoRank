import Link from "next/link";

const LogoMark = () => (
  <svg viewBox="0 0 48 48" aria-hidden="true">
    <path d="M10 27C9 15 16 7 25 7c9 0 15 7 14 16-1 9-7 18-17 18-8 0-13-5-12-14Z" />
    <path d="M13 23c4-1 7-5 8-10 2 5 7 8 15 8" />
    <path d="M20 31c2 2 5 2 8 0" />
  </svg>
);

export function Header() {
  return (
    <header className="topbar">
      <Link className="brand" href="/" aria-label="머랭 홈">
        <span className="brand-mark"><LogoMark /></span>
        <span className="brand-word">머랭</span>
        <span className="brand-note">머리랭킹</span>
      </Link>
      <nav aria-label="주요 메뉴">
        <Link href="/#ranking">랭킹</Link>
        <Link href="/#styles">스타일</Link>
        <Link href="/#method">랭킹 기준</Link>
        <Link href="/collections">수집 현황</Link>
      </nav>
      <Link className="ghost-button" href="/#styles">내 스타일 찾기</Link>
    </header>
  );
}

