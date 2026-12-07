// TypeScript implementation placeholder: apps/web/src/components/reservations/ReservationStatus.tsx
import type {
  ReservationStatus as ReservationStatusType,
} from "../../types/reservation";

const LABELS: Record<
  ReservationStatusType,
  string
> = {
  PENDING: "Pending",
  CONFIRMED: "Confirmed",
  ACTIVE: "Active",
  COMPLETED: "Completed",
  CANCELLED: "Cancelled",
  EXPIRED: "Expired",
  FAILED: "Failed",
};

export interface ReservationStatusProps {
  status: ReservationStatusType;
}

export function ReservationStatus({
  status,
}: ReservationStatusProps) {
  return (
    <span
      className={`reservation-status reservation-status--${status.toLowerCase()}`}
      aria-label={`Reservation status: ${LABELS[status]}`}
    >
      {LABELS[status]}
    </span>
  );
}