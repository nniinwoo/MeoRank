export function scoreToCookieRating(score: number) {
  return Math.round(Math.min(100, Math.max(0, score)) / 10) / 2;
}

export function CookieRating({ score }: { score: number }) {
  const rating = scoreToCookieRating(score);
  const ratingLabel = Number.isInteger(rating) ? rating.toFixed(0) : rating.toFixed(1);

  return (
    <div className="cookie-rating" role="img" aria-label={`머랭쿠키 ${ratingLabel}개, 5개 만점`}>
      <span className="cookie-rating-name">머랭쿠키</span>
      <span className="cookie-rating-icons" aria-hidden="true">
        {Array.from({ length: 5 }, (_, index) => {
          const fill = Math.min(1, Math.max(0, rating - index));

          return (
            <span className="cookie-rating-icon" key={index}>
              <span className="cookie-rating-fill" style={{ width: `${fill * 100}%` }} />
            </span>
          );
        })}
      </span>
      <span className="cookie-rating-value">{ratingLabel}개</span>
    </div>
  );
}
