// TypeScript implementation placeholder: apps/web/src/components/assets/AvailabilityBadge.tsx
import type { AssetStatus } from "../../types/asset";

export interface AvailabilityBadgeProps {
  status: AssetStatus;
}

const LABELS: Record<AssetStatus, string> = {
  AVAILABLE: "Available",
  RESERVED: "Reserved",
  IN_USE: "In use",
  MAINTENANCE: "Maintenance",
  INACTIVE: "Inactive",
};

export function AvailabilityBadge({
  status,
}: AvailabilityBadgeProps) {
  return (
    <span
      className={`availability-badge availability-badge--${status.toLowerCase()}`}
      aria-label={`Asset status: ${LABELS[status]}`}
    >
      <span
        className="availability-badge__dot"
        aria-hidden="true"
      />
      {LABELS[status]}
    </span>
  );
}