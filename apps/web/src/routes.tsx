// TypeScript implementation placeholder: apps/web/src/routes.tsx
import {
  Navigate,
  Outlet,
  Route,
  Routes,
  Link,
} from "react-router-dom";

function AppShell() {
  return (
    <div className="app-shell">
      <header className="app-header">
        <div className="app-header__inner">
          <Link className="brand" to="/">
            <img
              className="brand__logo"
              src="/logo.svg"
              alt=""
              aria-hidden="true"
            />

            <span className="brand__name">
              Real-Time Asset Exchange
            </span>
          </Link>

          <nav className="navigation" aria-label="Primary navigation">
            <Link to="/assets">Assets</Link>
            <Link to="/reservations">Reservations</Link>
            <Link to="/allocations">Allocations</Link>
          </nav>
        </div>
      </header>

      <main className="app-content">
        <Outlet />
      </main>
    </div>
  );
}

function DashboardPage() {
  return (
    <section className="page">
      <div className="page__header">
        <p className="eyebrow">Platform</p>

        <h1>Real-Time Asset Exchange</h1>

        <p className="page__description">
          Discover assets, monitor availability, and manage reservations
          through the exchange platform.
        </p>
      </div>

      <div className="card-grid">
        <Link className="card card--interactive" to="/assets">
          <span className="card__label">Marketplace</span>
          <h2>Assets</h2>
          <p>
            Discover assets and inspect their current availability.
          </p>
        </Link>

        <Link className="card card--interactive" to="/reservations">
          <span className="card__label">Reservations</span>
          <h2>Reservations</h2>
          <p>
            Review reservation activity and lifecycle state.
          </p>
        </Link>

        <Link className="card card--interactive" to="/allocations">
          <span className="card__label">Operations</span>
          <h2>Allocations</h2>
          <p>
            Inspect resource allocation and assignment state.
          </p>
        </Link>
      </div>
    </section>
  );
}

function AssetsPage() {
  return (
    <section className="page">
      <div className="page__header">
        <p className="eyebrow">Marketplace</p>
        <h1>Assets</h1>
        <p className="page__description">
          Asset discovery will be connected to the marketplace API in a
          subsequent implementation batch.
        </p>
      </div>
    </section>
  );
}

function ReservationsPage() {
  return (
    <section className="page">
      <div className="page__header">
        <p className="eyebrow">Transactions</p>
        <h1>Reservations</h1>
        <p className="page__description">
          Reservation workflows will be connected to the reservation
          service in a subsequent implementation batch.
        </p>
      </div>
    </section>
  );
}

function AllocationsPage() {
  return (
    <section className="page">
      <div className="page__header">
        <p className="eyebrow">Operations</p>
        <h1>Allocations</h1>
        <p className="page__description">
          Allocation visibility will be connected to the allocation
          service in a subsequent implementation batch.
        </p>
      </div>
    </section>
  );
}

function NotFoundPage() {
  return (
    <section className="page page--centered">
      <div className="card">
        <p className="eyebrow">404</p>
        <h1>Page not found</h1>
        <p className="page__description">
          The requested resource does not exist.
        </p>

        <Link className="button" to="/">
          Return to dashboard
        </Link>
      </div>
    </section>
  );
}

export function AppRoutes() {
  return (
    <Routes>
      <Route element={<AppShell />}>
        <Route index element={<DashboardPage />} />

        <Route path="assets" element={<AssetsPage />} />

        <Route path="reservations" element={<ReservationsPage />} />

        <Route path="allocations" element={<AllocationsPage />} />

        <Route path="404" element={<NotFoundPage />} />

        <Route path="*" element={<Navigate to="/404" replace />} />
      </Route>
    </Routes>
  );
}