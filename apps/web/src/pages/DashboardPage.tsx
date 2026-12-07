// TypeScript implementation placeholder: apps/web/src/pages/DashboardPage.tsx
import { Link } from "react-router-dom";
import { useAuth } from "../hooks/useAuth";
import { useAssets } from "../hooks/useAssets";
import { useReservations } from "../hooks/useReservations";
import { AssetList } from "../components/assets/AssetList";
import { ReservationCard } from "../components/reservations/ReservationCard";
import { EmptyState } from "../components/common/EmptyState";
import { Loading } from "../components/common/Loading";
import { ErrorMessage } from "../components/common/ErrorMessage";

export function DashboardPage() {
  const { user } = useAuth();

  const {
    assets,
    isLoading: assetsLoading,
    error: assetsError,
    reload: reloadAssets,
  } = useAssets({
    page: 0,
    pageSize: 6,
  });

  const {
    reservations,
    isLoading: reservationsLoading,
    error: reservationsError,
    reload: reloadReservations,
  } = useReservations({
    page: 0,
    pageSize: 5,
  });

  const isLoading =
    assetsLoading || reservationsLoading;

  if (isLoading) {
    return (
      <Loading
        fullPage
        label="Loading dashboard…"
      />
    );
  }

  return (
    <main className="page">
      <header className="page-header">
        <div>
          <span className="page-header__eyebrow">
            Overview
          </span>

          <h1>
            Welcome back
            {user?.name ? `, ${user.name}` : ""}
          </h1>

          <p>
            Monitor assets, availability, and
            reservations from one place.
          </p>
        </div>

        <div className="page-header__actions">
          <Link
            className="button button--primary"
            to="/marketplace"
          >
            Browse marketplace
          </Link>
        </div>
      </header>

      <section className="metrics-grid">
        <article className="metric-card">
          <span>Available assets</span>
          <strong>
            {
              assets.filter(
                (asset) =>
                  asset.status === "AVAILABLE",
              ).length
            }
          </strong>
        </article>

        <article className="metric-card">
          <span>Tracked assets</span>
          <strong>{assets.length}</strong>
        </article>

        <article className="metric-card">
          <span>Reservations</span>
          <strong>{reservations.length}</strong>
        </article>

        <article className="metric-card">
          <span>Active reservations</span>
          <strong>
            {
              reservations.filter(
                (reservation) =>
                  reservation.status ===
                    "ACTIVE" ||
                  reservation.status ===
                    "CONFIRMED",
              ).length
            }
          </strong>
        </article>
      </section>

      <div className="dashboard-grid">
        <section className="dashboard-section">
          <div className="section-header">
            <div>
              <h2>Available assets</h2>
              <p>
                Assets currently visible to
                marketplace users.
              </p>
            </div>

            <Link to="/marketplace">
              View all
            </Link>
          </div>

          {assetsError ? (
            <ErrorMessage
              message={assetsError}
              action={
                <button
                  type="button"
                  onClick={reloadAssets}
                >
                  Retry
                </button>
              }
            />
          ) : (
            <AssetList assets={assets} />
          )}
        </section>

        <section className="dashboard-section">
          <div className="section-header">
            <div>
              <h2>Recent reservations</h2>
              <p>
                Your latest reservation activity.
              </p>
            </div>

            <Link to="/reservations">
              View all
            </Link>
          </div>

          {reservationsError ? (
            <ErrorMessage
              message={reservationsError}
              action={
                <button
                  type="button"
                  onClick={reloadReservations}
                >
                  Retry
                </button>
              }
            />
          ) : reservations.length === 0 ? (
            <EmptyState
              title="No reservations yet"
              description="Reservations created through the marketplace will appear here."
              action={
                <Link
                  className="button button--secondary"
                  to="/marketplace"
                >
                  Find an asset
                </Link>
              }
            />
          ) : (
            <div className="reservation-list">
              {reservations.map((reservation) => (
                <ReservationCard
                  key={reservation.id}
                  reservation={reservation}
                />
              ))}
            </div>
          )}
        </section>
      </div>
    </main>
  );
}