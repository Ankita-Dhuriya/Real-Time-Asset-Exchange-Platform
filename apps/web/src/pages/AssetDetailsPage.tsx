// TypeScript implementation placeholder: apps/web/src/pages/AssetDetailsPage.tsx
import { useState } from "react";
import {
  Link,
  useNavigate,
  useParams,
} from "react-router-dom";
import { useAsset } from "../hooks/useAssets";
import { useAvailability } from "../hooks/useAvailability";
import { usePricing } from "../hooks/usePricing";
import { AvailabilityBadge } from "../components/assets/AvailabilityBadge";
import { CapacityManager } from "../components/provider/CapacityManager";
import { ReservationForm } from "../components/reservations/ReservationForm";
import { Modal } from "../components/common/Modal";
import { Loading } from "../components/common/Loading";
import { ErrorMessage } from "../components/common/ErrorMessage";
import { Button } from "../components/common/Button";
import type { CreateReservationRequest } from "../types/reservation";

export function AssetDetailsPage() {
  const { assetId } = useParams<{
    assetId: string;
  }>();

  const navigate = useNavigate();

  const {
    asset,
    isLoading,
    error,
    reload,
  } = useAsset(assetId);

  const [reservationOpen, setReservationOpen] =
    useState(false);
  const [reservationError, setReservationError] =
    useState<string | null>(null);

  const [reservationRequest, setReservationRequest] =
    useState<CreateReservationRequest | undefined>();

  const availability = useAvailability(
    reservationRequest
      ? {
          assetId: reservationRequest.assetId,
          startTime: reservationRequest.startTime,
          endTime: reservationRequest.endTime,
          quantity: reservationRequest.quantity,
        }
      : undefined,
  );

  const pricing = usePricing(
    reservationRequest
      ? {
          assetId: reservationRequest.assetId,
          startTime: reservationRequest.startTime,
          endTime: reservationRequest.endTime,
          quantity: reservationRequest.quantity,
        }
      : undefined,
  );

  if (isLoading) {
    return (
      <Loading
        fullPage
        label="Loading asset…"
      />
    );
  }

  if (error || !asset) {
    return (
      <main className="page">
        <ErrorMessage
          message={error ?? "Asset not found."}
          action={
            <div className="page-header__actions">
              <Button
                variant="secondary"
                onClick={reload}
              >
                Retry
              </Button>

              <Link
                className="button button--ghost"
                to="/marketplace"
              >
                Back to marketplace
              </Link>
            </div>
          }
        />
      </main>
    );
  }

  const handleReservationSubmit = async (
    request: CreateReservationRequest,
  ) => {
    setReservationError(null);
    setReservationRequest(request);

    if (
      availability.result &&
      !availability.result.available
    ) {
      setReservationError(
        "The requested quantity is not currently available.",
      );
      return;
    }

    try {
      const { createReservation } =
        await import("../api/reservations");

      const reservation =
        await createReservation(
          request,
          crypto.randomUUID(),
        );

      setReservationOpen(false);
      navigate(
        `/reservations?id=${encodeURIComponent(
          reservation.id,
        )}`,
      );
    } catch (err) {
      setReservationError(
        err instanceof Error
          ? err.message
          : "Unable to create reservation.",
      );
    }
  };

  return (
    <main className="page">
      <div className="breadcrumb">
        <Link to="/marketplace">
          Marketplace
        </Link>
        <span>/</span>
        <span>{asset.name}</span>
      </div>

      <header className="page-header">
        <div>
          <span className="page-header__eyebrow">
            Asset details
          </span>

          <h1>{asset.name}</h1>

          <p>
            {asset.category} ·{" "}
            {asset.location.name ??
              "Location unavailable"}
          </p>
        </div>

        <div className="page-header__actions">
          <AvailabilityBadge
            status={asset.status}
          />

          <Button
            disabled={
              asset.status !== "AVAILABLE"
            }
            onClick={() =>
              setReservationOpen(true)
            }
          >
            Reserve asset
          </Button>
        </div>
      </header>

      <div className="details-grid">
        <section className="dashboard-section">
          <h2>Asset information</h2>

          <dl className="details-list">
            <div>
              <dt>Asset ID</dt>
              <dd>{asset.id}</dd>
            </div>

            <div>
              <dt>Category</dt>
              <dd>{asset.category}</dd>
            </div>

            <div>
              <dt>Status</dt>
              <dd>{asset.status}</dd>
            </div>

            <div>
              <dt>Location</dt>
              <dd>
                {asset.location.name ??
                  `${asset.location.latitude}, ${asset.location.longitude}`}
              </dd>
            </div>
          </dl>
        </section>

        <section className="dashboard-section">
          <h2>Capacity</h2>

          <div className="capacity-summary">
            <div>
              <span>Total</span>
              <strong>
                {asset.capacity.total}
              </strong>
            </div>

            <div>
              <span>Reserved</span>
              <strong>
                {asset.capacity.reserved}
              </strong>
            </div>

            <div>
              <span>Available</span>
              <strong>
                {asset.capacity.available}
              </strong>
            </div>
          </div>
        </section>
      </div>

      <Modal
        open={reservationOpen}
        title={`Reserve ${asset.name}`}
        onClose={() => {
          if (!availability.isLoading) {
            setReservationOpen(false);
          }
        }}
      >
        <ReservationForm
          assetId={asset.id}
          loading={
            availability.isLoading ||
            pricing.isLoading
          }
          onSubmit={handleReservationSubmit}
          onCancel={() =>
            setReservationOpen(false)
          }
        />

        {reservationError && (
          <ErrorMessage
            message={reservationError}
            title="Reservation unavailable"
          />
        )}

        {availability.result && (
          <div className="quote-panel">
            <span>Availability</span>
            <strong>
              {availability.result.available
                ? "Available"
                : "Unavailable"}
            </strong>

            <small>
              {availability.result.availableQuantity}{" "}
              units available
            </small>
          </div>
        )}

        {pricing.quote && (
          <div className="quote-panel">
            <span>Estimated price</span>
            <strong>
              {pricing.quote.total.amount.toLocaleString(
                undefined,
                {
                  minimumFractionDigits: 2,
                  maximumFractionDigits: 2,
                },
              )}{" "}
              {pricing.quote.total.currency}
            </strong>
          </div>
        )}
      </Modal>

      <section className="dashboard-section">
        <CapacityManager
          asset={asset}
          onUpdated={() => {
            void reload();
          }}
        />
      </section>
    </main>
  );
}