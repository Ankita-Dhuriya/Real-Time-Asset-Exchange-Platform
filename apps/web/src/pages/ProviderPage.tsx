// TypeScript implementation placeholder: apps/web/src/pages/ProviderPage.tsx
import { useState } from "react";
import { Link } from "react-router-dom";
import { ProviderDashboard } from "../components/provider/ProviderDashboard";
import { CapacityManager } from "../components/provider/CapacityManager";
import { useAssets } from "../hooks/useAssets";
import { ErrorMessage } from "../components/common/ErrorMessage";
import { Loading } from "../components/common/Loading";

export function ProviderPage() {
  const {
    assets,
    isLoading,
    error,
    reload,
  } = useAssets({
    page: 0,
    pageSize: 50,
  });

  const [selectedAssetId, setSelectedAssetId] =
    useState<string | null>(null);

  const selectedAsset =
    assets.find(
      (asset) => asset.id === selectedAssetId,
    ) ?? null;

  if (isLoading) {
    return (
      <Loading
        fullPage
        label="Loading provider tools…"
      />
    );
  }

  if (error) {
    return (
      <main className="page">
        <ErrorMessage
          message={error}
          action={
            <button
              type="button"
              onClick={reload}
            >
              Retry
            </button>
          }
        />
      </main>
    );
  }

  return (
    <main className="page">
      <div className="breadcrumb">
        <Link to="/">Dashboard</Link>
        <span>/</span>
        <span>Provider</span>
      </div>

      <ProviderDashboard />

      <section className="dashboard-section">
        <div className="section-header">
          <div>
            <h2>Capacity controls</h2>
            <p>
              Select an asset to manage its
              operational capacity.
            </p>
          </div>
        </div>

        {assets.length === 0 ? (
          <p>No provider assets are available.</p>
        ) : (
          <div className="form-field">
            <label htmlFor="provider-asset">
              Asset
            </label>

            <select
              id="provider-asset"
              value={selectedAssetId ?? ""}
              onChange={(event) =>
                setSelectedAssetId(
                  event.target.value || null,
                )
              }
            >
              <option value="">
                Select an asset
              </option>

              {assets.map((asset) => (
                <option
                  key={asset.id}
                  value={asset.id}
                >
                  {asset.name}
                </option>
              ))}
            </select>
          </div>
        )}

        {selectedAsset && (
          <CapacityManager
            asset={selectedAsset}
            onUpdated={reload}
          />
        )}
      </section>
    </main>
  );
}