// TypeScript implementation placeholder: apps/web/src/components/reservations/ReservationCard.tsx
import type { Reservation } from "../../types/reservation";
import { Button } from "../common/Button";
import { ReservationStatus } from "./ReservationStatus";

export interface ReservationCardProps {
  reservation: Reservation;
  onCancel?: (reservation: Reservation) => void;
  cancelling?: boolean;
}

function formatDateTime(value: string): string {
  const date = new Date(value);

  if (Number.isNaN(date.getTime())) {
    return value;
  }

  return new Intl.DateTimeFormat(undefined, {
    dateStyle: "medium",
    timeStyle: "short",
  }).format(date);
}

export function ReservationCard({
  reservation,
  onCancel,
  cancelling = false,
}: ReservationCardProps) {
  const cancellable =
    reservation.status === "PENDING" ||
    reservation.status === "CONFIRMED";

  return (
    <article className="reservation-card">
      <div className="reservation-card__header">
        <div>
          <span className="reservation-card__label">
            Reservation
          </span>

          <h3>{reservation.id}</h3>
        </div>

        <ReservationStatus
          status={reservation.status}
        />
      </div>

      <dl className="reservation-card__details">
        <div>
          <dt>Asset</dt>
          <dd>{reservation.assetId}</dd>
        </div>

        <div>
          <dt>Quantity</dt>
          <dd>{reservation.quantity}</dd>
        </div>

        <div>
          <dt>Start</dt>
          <dd>{formatDateTime(reservation.startTime)}</dd>
        </div>

        <div>
          <dt>End</dt>
          <dd>{formatDateTime(reservation.endTime)}</dd>
        </div>
      </dl>

      {onCancel && cancellable && (
        <div className="reservation-card__actions">
          <Button
            variant="danger"
            loading={cancelling}
            onClick={() => onCancel(reservation)}
          >
            Cancel reservation
          </Button>
        </div>
      )}
    </article>
  );
}