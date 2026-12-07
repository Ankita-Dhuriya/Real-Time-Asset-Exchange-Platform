// TypeScript implementation placeholder: apps/web/src/components/provider/CapacityManager.tsx
import {
  useEffect,
  useState,
} from "react";
import type { Asset } from "../../types/asset";
import { updateAsset } from "../../api/assets";
import { Button } from "../common/Button";
import { ErrorMessage } from "../common/ErrorMessage";

export interface CapacityManagerProps {
  asset: Asset;
  onUpdated?: (asset: Asset) => void;
}

export function CapacityManager({
  asset,
  onUpdated,
}: CapacityManagerProps) {
  const [capacity, setCapacity] = useState(
    asset.capacity.total,
  );
  const [reserved, setReserved] = useState(
    asset.capacity.reserved,
  );
  const [isSaving, setIsSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [saved, setSaved] = useState(false);

  useEffect(() => {
    setCapacity(asset.capacity.total);
    setReserved(asset.capacity.reserved);
  }, [
    asset.id,
    asset.capacity.total,
    asset.capacity.reserved,
  ]);

  const available = Math.max(
    capacity - reserved,
    0,
  );

  const handleSave = async () => {
    if (!Number.isInteger(capacity) || capacity < 0) {
      setError(
        "Capacity must be a non-negative integer.",
      );
      return;
    }

    if (
      !Number.isInteger(reserved) ||
      reserved < 0 ||
      reserved > capacity
    ) {
      setError(
        "Reserved capacity must be between zero and total capacity.",
      );
      return;
    }

    setIsSaving(true);
    setError(null);
    setSaved(false);

    try {
      const updated = await updateAsset(asset.id, {
        capacity: {
          ...asset.capacity,
          total: capacity,
          reserved,
          available,
        },
      });

      onUpdated?.(updated);
      setSaved(true);
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : "Unable to update capacity.",
      );
    } finally {
      setIsSaving(false);
    }
  };

  return (
    <section className="capacity-manager">
      <header className="section-header">
        <div>
          <h2>Capacity management</h2>
          <p>
            Adjust the asset's total and currently reserved
            capacity.
          </p>
        </div>
      </header>

      {error && (
        <ErrorMessage message={error} />
      )}

      <div className="capacity-manager__fields">
        <div className="form-field">
          <label htmlFor={`capacity-total-${asset.id}`}>
            Total capacity
          </label>

          <input
            id={`capacity-total-${asset.id}`}
            type="number"
            min={0}
            step={1}
            value={capacity}
            onChange={(event) => {
              setSaved(false);
              setCapacity(Number(event.target.value));
            }}
          />
        </div>

        <div className="form-field">
          <label htmlFor={`capacity-reserved-${asset.id}`}>
            Reserved capacity
          </label>

          <input
            id={`capacity-reserved-${asset.id}`}
            type="number"
            min={0}
            step={1}
            value={reserved}
            onChange={(event) => {
              setSaved(false);
              setReserved(Number(event.target.value));
            }}
          />
        </div>

        <div className="capacity-manager__summary">
          <span>Available capacity</span>
          <strong>{available}</strong>
        </div>
      </div>

      <div className="capacity-manager__actions">
        <Button
          loading={isSaving}
          onClick={handleSave}
        >
          Save capacity
        </Button>

        {saved && (
          <span
            className="capacity-manager__saved"
            role="status"
          >
            Capacity updated.
          </span>
        )}
      </div>
    </section>
  );
}