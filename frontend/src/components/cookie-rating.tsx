export function scoreToCookieCount(score: number) {
  return Math.round(Math.min(100, Math.max(0, score)) / 10) / 2;
}

export function TrendCookieScale({ score }: { score: number }) {
  const cookieCount = scoreToCookieCount(score);
  const countLabel = Number.isInteger(cookieCount)
    ? cookieCount.toFixed(0)
    : cookieCount.toFixed(1);

  return (
    <div
      className="cookie-rating"
      role="img"
      aria-label={`트렌드 점수 ${score.toFixed(1)}점을 5개 기준으로 환산한 머랭쿠키 ${countLabel}개`}
    >
      <span className="cookie-rating-name">점수 환산</span>
      <span className="cookie-rating-icons" aria-hidden="true">
        {Array.from({ length: 5 }, (_, index) => {
          const fill = Math.min(1, Math.max(0, cookieCount - index));

          return (
            <span className="cookie-rating-icon" key={index}>
              <span className="cookie-rating-fill" style={{ width: `${fill * 100}%` }} />
            </span>
          );
        })}
      </span>
      <span className="cookie-rating-value">{countLabel}개</span>
    </div>
  );
}
