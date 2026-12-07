// TypeScript implementation placeholder: apps/web/src/pages/MarketplacePage.tsx
import {
  FormEvent,
  useMemo,
  useState,
} from "react";
import { useNavigate } from "react-router-dom";
import { useAssets } from "../hooks/useAssets";
import type {
  AssetCategory,
  AssetSearchFilters,
} from "../types/asset";
import { AssetList } from "../components/assets/AssetList";
import { Button } from "../components/common/Button";

const categories: AssetCategory[] = [
  "DRONE",
  "VEHICLE",
  "EQUIPMENT",
  "WAREHOUSE",
  "MACHINE",
  "OTHER",
];

export function MarketplacePage() {
  const navigate = useNavigate();

  const [query, setQuery] = useState("");
  const [category, setCategory] =
    useState<AssetCategory | "">("");
  const [location, setLocation] = useState("");
  const [page, setPage] = useState(0);

  const filters = useMemo<AssetSearchFilters>(
    () => ({
      query: query.trim() || undefined,
      category: category || undefined,
      location: location.trim() || undefined,
      page,
      pageSize: 12,
    }),
    [query, category, location, page],
  );

  const {
    assets,
    total,
    hasNext,
    isLoading,
    error,
    reload,
  } = useAssets(filters);

  const handleSubmit = (
    event: FormEvent<HTMLFormElement>,
  ) => {
    event.preventDefault();
    setPage(0);
  };

  return (
    <main className="page">
      <header className="page-header">
        <div>
          <span className="page-header__eyebrow">
            Marketplace
          </span>

          <h1>Find available assets</h1>

          <p>
            Search asset inventory by category,
            location, and operational state.
          </p>
        </div>
      </header>

      <section className="search-panel">
        <form
          className="search-form"
          onSubmit={handleSubmit}
        >
          <div className="form-field">
            <label htmlFor="marketplace-query">
              Search
            </label>

            <input
              id="marketplace-query"
              type="search"
              placeholder="Search by asset name…"
              value={query}
              onChange={(event) =>
                setQuery(event.target.value)
              }
            />
          </div>

          <div className="form-field">
            <label htmlFor="marketplace-category">
              Category
            </label>

            <select
              id="marketplace-category"
              value={category}
              onChange={(event) => {
                setCategory(
                  event.target
                    .value as AssetCategory | "",
                );
                setPage(0);
              }}
            >
              <option value="">All categories</option>

              {categories.map((item) => (
                <option
                  key={item}
                  value={item}
                >
                  {item}
                </option>
              ))}
            </select>
          </div>

          <div className="form-field">
            <label htmlFor="marketplace-location">
              Location
            </label>

            <input
              id="marketplace-location"
              type="text"
              placeholder="City or region"
              value={location}
              onChange={(event) =>
                setLocation(event.target.value)
              }
            />
          </div>

          <div className="search-form__action">
            <Button type="submit">
              Search
            </Button>
          </div>
        </form>
      </section>

      <section className="dashboard-section">
        <div className="section-header">
          <div>
            <h2>Assets</h2>
            <p>
              {total} matching asset
              {total === 1 ? "" : "s"} found.
            </p>
          </div>
        </div>

        <AssetList
          assets={assets}
          isLoading={isLoading}
          error={error}
          onRetry={reload}
          onSelect={(asset) =>
            navigate(`/assets/${asset.id}`)
          }
        />

        {!isLoading && !error && (
          <div className="pagination">
            <Button
              variant="secondary"
              disabled={page === 0}
              onClick={() =>
                setPage((current) =>
                  Math.max(current - 1, 0),
                )
              }
            >
              Previous
            </Button>

            <span>
              Page {page + 1}
            </span>

            <Button
              variant="secondary"
              disabled={!hasNext}
              onClick={() =>
                setPage((current) => current + 1)
              }
            >
              Next
            </Button>
          </div>
        )}
      </section>
    </main>
  );
}