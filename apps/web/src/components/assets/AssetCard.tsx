// TypeScript implementation placeholder: apps/web/src/components/assets/AssetCard.tsx
import type { Asset } from "../../types/asset";
import { AvailabilityBadge } from "./AvailabilityBadge";

export interface AssetCardProps {
  asset: Asset;
  onSelect?: (asset: Asset) => void;
}

export function AssetCard({
  asset,
  onSelect,
}: AssetCardProps) {
  const isInteractive = Boolean(onSelect);

  const content = (
    <>
      <div className="asset-card__header">
        <div>
          <h3>{asset.name}</h3>
          <span className="asset-card__category">
            {asset.category}
          </span>
        </div>

        <AvailabilityBadge status={asset.status} />
      </div>

      <div className="asset-card__details">
        <div>
          <span>Location</span>
          <strong>
            {asset.location.name ??
              `${asset.location.latitude}, ${asset.location.longitude}`}
          </strong>
        </div>

        <div>
          <span>Capacity</span>
          <strong>
            {asset.capacity.total}
          </strong>
        </div>
      </div>
    </>
  );

  if (!isInteractive) {
    return (
      <article className="asset-card">
        {content}
      </article>
    );
  }

  return (
    <button
      type="button"
      className="asset-card asset-card--interactive"
      onClick={() => onSelect(asset)}
    >
      {content}
    </button>
  );
}