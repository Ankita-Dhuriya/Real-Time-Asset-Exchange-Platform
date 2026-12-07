// TypeScript implementation placeholder: apps/web/src/pages/ReservationPage.tsx
import {
  useMemo,
  useState,
} from "react";
import { Link, useSearchParams } from "react-router-dom";
import { useReservations } from "../hooks/useReservations";
import { ReservationCard } from "../components/reservations/ReservationCard";
import { EmptyState } from "../components/common/EmptyState";
import { ErrorMessage } from "../components/common/ErrorMessage";
import { Loading } from "../components/common/Loading";
import { Modal } from "../components/common/Modal";
import { Button } from "../components/common/Button";
import type { Reservation } from "../types/reservation";

export function ReservationPage() {
  const [searchParams] = useSearchParams();
  const selectedId = searchParams.get("id");

  const {
    reservations,
    isLoading,
    isMutating,
    error,
    cancel,
    reload,
  } = useReservations({
    page: 0,
    pageSize: 50,
  });

  const [selectedReservation, setSelectedReservation] =
    useState<Reservation | null>(null);

  const highlightedReservation = useMemo(
    () =>
      selectedId
        ? reservations.find(
            (reservation) =>
              reservation.id === selectedId,
          )
        : undefined,
    [reservations, selectedId],
  );

  if (isLoading) {
    return (
      <Loading
        fullPage
        label="Loading reservations…"
      />
    );
  }

  const handleCancel = async (
    reservation: Reservation,
  ) => {
    try {
      await cancel(
        reservation,
        "Cancelled by user",
      );
      setSelectedReservation(null);
    } catch {
      // Error is exposed by the hook.
    }
  };

  return (
    <main className="page">
      <header className="page-header">
        <div>
          <span className="page-header__eyebrow">
            Reservations
          </span>

          <h1>Your reservations</h1>

          <p>
            Review reservation state and manage
            cancellable bookings.
          </p>
        </div>

        <Link
          className="button button--primary"
          to="/marketplace"
        >
          Find an asset
        </Link>
      </header>

      {error && (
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
      )}

      {reservations.length === 0 ? (
        <EmptyState
          title="No reservations"
          description="Once you reserve an asset, your reservation will appear here."
          action={
            <Link
              className="button button--primary"
              to="/marketplace"
            >
              Browse marketplace
            </Link>
          }
        />
      ) : (
        <section className="reservation-list">
          {reservations.map((reservation) => (
            <div
              key={reservation.id}
              onClick={() =>
                setSelectedReservation(
                  reservation,
                )
              }
              role="button"
              tabIndex={0}
              onKeyDown={(event) => {
                if (
                  event.key === "Enter" ||
                  event.key === " "
                ) {
                  event.preventDefault();
                  setSelectedReservation(
                    reservation,
                  );
                }
              }}
            >
              <ReservationCard
                reservation={reservation}
              />
            </div>
          ))}
        </section>
      )}

      <Modal
        open={Boolean(selectedReservation)}
        title="Reservation details"
        onClose={() =>
          setSelectedReservation(null)
        }
      >
        {selectedReservation && (
          <>
            <ReservationCard
              reservation={selectedReservation}
            />

            {(selectedReservation.status ===
              "PENDING" ||
              selectedReservation.status ===
                "CONFIRMED") && (
              <div className="modal__actions">
                <Button
                  variant="danger"
                  loading={isMutating}
                  onClick={() =>
                    void handleCancel(
                      selectedReservation,
                    )
                  }
                >
                  Cancel reservation
                </Button>
              </div>
            )}
          </>
        )}
      </Modal>

      {highlightedReservation &&
        highlightedReservation.id !==
          selectedReservation?.id && (
          <section className="dashboard-section">
            <div className="section-header">
              <h2>Created reservation</h2>
            </div>

            <ReservationCard
              reservation={highlightedReservation}
            />
          </section>
        )}
    </main>
  );
}