// TypeScript implementation placeholder: apps/web/src/components/assets/AssetList.tsx
import type { Asset } from "../../types/asset";
import { EmptyState } from "../common/EmptyState";
import { ErrorMessage } from "../common/ErrorMessage";
import { Loading } from "../common/Loading";
import { AssetCard } from "./AssetCard";

export interface AssetListProps {
  assets: Asset[];
  isLoading?: boolean;
  error?: string | null;
  onSelect?: (asset: Asset) => void;
  onRetry?: () => void;
}

export function AssetList({
  assets,
  isLoading = false,
  error,
  onSelect,
  onRetry,
}: AssetListProps) {
  if (isLoading) {
    return <Loading label="Loading assets…" />;
  }

  if (error) {
    return (
      <ErrorMessage
        message={error}
        action={
          onRetry ? (
            <button
              type="button"
              onClick={onRetry}
            >
              Retry
            </button>
          ) : undefined
        }
      />
    );
  }

  if (assets.length === 0) {
    return (
      <EmptyState
        title="No assets found"
        description="Try changing your search or availability criteria."
      />
    );
  }

  return (
    <div className="asset-list">
      {assets.map((asset) => (
        <AssetCard
          key={asset.id}
          asset={asset}
          onSelect={onSelect}
        />
      ))}
    </div>
  );
}