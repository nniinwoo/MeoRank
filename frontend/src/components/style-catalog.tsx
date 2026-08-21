"use client";

import Image from "next/image";
import Link from "next/link";
import { useEffect, useState } from "react";
import type { FormEvent } from "react";
import { fetchStyles } from "@/lib/api";
import { getStyleImage } from "@/lib/style-images";
import type { HairStyle, StyleFilters } from "@/lib/types";

const categories = [
  { value: "", label: "전체" },
  { value: "펌", label: "펌" },
  { value: "커트", label: "커트" },
  { value: "스타일링", label: "스타일링" },
];

const lengths = [
  { value: "", label: "전체 길이" },
  { value: "숏", label: "숏" },
  { value: "미디엄", label: "미디엄" },
  { value: "롱", label: "롱" },
];

export function StyleCatalog() {
  const [draftQuery, setDraftQuery] = useState("");
  const [filters, setFilters] = useState<StyleFilters>({});
  const [styles, setStyles] = useState<HairStyle[]>([]);
  const [status, setStatus] = useState<"loading" | "success" | "error">("loading");
  const [requestVersion, setRequestVersion] = useState(0);

  useEffect(() => {
    let active = true;

    fetchStyles(filters)
      .then((nextStyles) => {
        if (active) {
          setStyles(nextStyles);
          setStatus("success");
        }
      })
      .catch(() => {
        if (active) {
          setStatus("error");
        }
      });

    return () => {
      active = false;
    };
  }, [filters, requestVersion]);

  const submitSearch = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    const query = draftQuery.trim();
    setStatus("loading");
    setFilters((current) => ({ ...current, query: query || undefined }));
  };

  const setFilter = (key: "category" | "lengthType", value: string) => {
    setStatus("loading");
    setFilters((current) => ({ ...current, [key]: value || undefined }));
  };

  const resetFilters = () => {
    setStatus("loading");
    setDraftQuery("");
    setFilters({});
  };

  const hasConditions = Boolean(draftQuery || filters.query || filters.category || filters.lengthType);

  return (
    <section
      className="section catalog-section"
      id="styles"
      aria-labelledby="style-catalog-title"
      aria-busy={status === "loading"}
    >
      <div className="section-heading compact">
        <div>
          <span className="section-kicker">STYLE FINDER</span>
          <h2 id="style-catalog-title">취향대로 골라보세요</h2>
        </div>
        <span className="catalog-source">백엔드 스타일 API 연결</span>
      </div>

      <div className="catalog-controls">
        <form className="catalog-search" role="search" onSubmit={submitSearch}>
          <label htmlFor="style-query">스타일 이름 또는 태그 검색</label>
          <div className="catalog-search-control">
            <input
              id="style-query"
              type="search"
              value={draftQuery}
              onChange={(event) => setDraftQuery(event.target.value)}
              placeholder="예: 쉐도우펌, 볼륨"
              autoComplete="off"
            />
            <button type="submit">검색</button>
          </div>
        </form>

        <div className="catalog-filter-groups">
          <fieldset>
            <legend>시술 카테고리</legend>
            <div className="filter-chips">
              {categories.map((option) => (
                <button
                  key={option.value || "all-categories"}
                  type="button"
                  aria-pressed={(filters.category ?? "") === option.value}
                  className={(filters.category ?? "") === option.value ? "active" : ""}
                  onClick={() => setFilter("category", option.value)}
                >
                  {option.label}
                </button>
              ))}
            </div>
          </fieldset>

          <fieldset>
            <legend>머리 길이</legend>
            <div className="filter-chips">
              {lengths.map((option) => (
                <button
                  key={option.value || "all-lengths"}
                  type="button"
                  aria-pressed={(filters.lengthType ?? "") === option.value}
                  className={(filters.lengthType ?? "") === option.value ? "active" : ""}
                  onClick={() => setFilter("lengthType", option.value)}
                >
                  {option.label}
                </button>
              ))}
            </div>
          </fieldset>
        </div>

        <div className="catalog-result-summary" aria-live="polite">
          <span>
            {status === "loading"
              ? "스타일을 불러오는 중입니다."
              : status === "error"
                ? "스타일 목록을 불러오지 못했습니다."
                : `${styles.length}개의 스타일`}
          </span>
          <button type="button" onClick={resetFilters} disabled={!hasConditions}>
            조건 초기화
          </button>
        </div>
      </div>

      {status === "loading" && (
        <div className="catalog-state" role="status">
          <span className="loading-dot" aria-hidden="true" />
          조건에 맞는 스타일을 찾고 있어요.
        </div>
      )}

      {status === "error" && (
        <div className="catalog-state catalog-error" role="alert">
          <strong>스타일을 불러오지 못했어요.</strong>
          <p>백엔드가 실행 중인지 확인한 뒤 다시 시도해 주세요.</p>
          <button
            type="button"
            onClick={() => {
              setStatus("loading");
              setRequestVersion((version) => version + 1);
            }}
          >
            다시 시도
          </button>
        </div>
      )}

      {status === "success" && styles.length === 0 && (
        <div className="catalog-state" role="status">
          <strong>조건에 맞는 스타일이 없어요.</strong>
          <p>검색어나 필터를 바꾸면 다른 스타일을 찾을 수 있어요.</p>
          <button type="button" onClick={resetFilters}>전체 스타일 보기</button>
        </div>
      )}

      {status === "success" && styles.length > 0 && (
        <div className="catalog-grid">
          {styles.map((item, index) => (
            <article className={`catalog-card catalog-${item.tone}`} key={item.slug}>
              <Link
                className="catalog-card-link"
                href={`/styles/${encodeURIComponent(item.slug)}`}
                aria-label={`${item.name} 상세 보기`}
              >
                <div className="catalog-art">
                  <Image
                    className="catalog-photo"
                    src={getStyleImage(item.slug)}
                    alt={`${item.name} 헤어스타일 예시`}
                    fill
                    sizes="(max-width: 700px) 50vw, (max-width: 1000px) 50vw, 25vw"
                  />
                  <span className="catalog-number">{String(index + 1).padStart(2, "0")}</span>
                  <span className="ai-image-badge">AI 생성 이미지</span>
                </div>
                <div className="catalog-copy">
                  <span>{item.category} · {item.lengthType}</span>
                  <h3>{item.name}</h3>
                  <p>{item.tags.join(" · ")}</p>
                </div>
              </Link>
            </article>
          ))}
        </div>
      )}
    </section>
  );
}
