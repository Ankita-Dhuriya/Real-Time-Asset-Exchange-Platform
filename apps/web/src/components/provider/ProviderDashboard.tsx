// TypeScript implementation placeholder: apps/web/src/components/provider/ProviderDashboard.tsx
import { useMemo } from "react";
import { useAssets } from "../../hooks/useAssets";
import { useReservations } from "../../hooks/useReservations";
import { EmptyState } from "../common/EmptyState";
import { ErrorMessage } from "../common/ErrorMessage";
import { Loading } from "../common/Loading";
import { AssetCard } from "../assets/AssetCard";

export function ProviderDashboard() {
  const assets = useAssets({
    page: 0,
    pageSize: 50,
  });

  const reservations = useReservations({
    page: 0,
    pageSize: 50,
  });

  const metrics = useMemo(() => {
    const availableAssets = assets.assets.filter(
      (asset) => asset.status === "AVAILABLE",
    ).length;

    const activeReservations =
      reservations.reservations.filter(
        (reservation) =>
          reservation.status === "ACTIVE" ||
          reservation.status === "CONFIRMED",
      ).length;

    return {
      totalAssets: assets.total,
      availableAssets,
      activeReservations,
    };
  }, [
    assets.assets,
    assets.total,
    reservations.reservations,
  ]);

  if (assets.isLoading || reservations.isLoading) {
    return <Loading label="Loading provider dashboard…" />;
  }

  if (assets.error) {
    return (
      <ErrorMessage
        message={assets.error}
        action={
          <button
            type="button"
            onClick={assets.reload}
          >
            Retry
          </button>
        }
      />
    );
  }

  return (
    <section className="provider-dashboard">
      <header className="page-header">
        <div>
          <span className="page-header__eyebrow">
            Provider
          </span>
          <h1>Operations dashboard</h1>
          <p>
            Monitor your assets, capacity, and active
            reservations.
          </p>
        </div>
      </header>

      <div className="metrics-grid">
        <article className="metric-card">
          <span>Total assets</span>
          <strong>{metrics.totalAssets}</strong>
        </article>

        <article className="metric-card">
          <span>Available assets</span>
          <strong>{metrics.availableAssets}</strong>
        </article>

        <article className="metric-card">
          <span>Active reservations</span>
          <strong>{metrics.activeReservations}</strong>
        </article>
      </div>

      <section className="dashboard-section">
        <div className="section-header">
          <div>
            <h2>Asset inventory</h2>
            <p>
              Current operational state of provider assets.
            </p>
          </div>
        </div>

        {assets.assets.length === 0 ? (
          <EmptyState
            title="No assets yet"
            description="Create an asset to begin offering capacity through the marketplace."
          />
        ) : (
          <div className="asset-list">
            {assets.assets.map((asset) => (
              <AssetCard
                key={asset.id}
                asset={asset}
              />
            ))}
          </div>
        )}
      </section>
    </section>
  );
}