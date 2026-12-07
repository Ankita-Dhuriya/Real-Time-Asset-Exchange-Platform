// TypeScript implementation placeholder: apps/web/src/pages/AdminPage.tsx
import {
  useCallback,
  useEffect,
  useState,
} from "react";
import {
  apiClient,
  ApiError,
} from "../api/client";
import { useAuth } from "../hooks/useAuth";
import { ErrorMessage } from "../components/common/ErrorMessage";
import { Loading } from "../components/common/Loading";
import { Button } from "../components/common/Button";

interface SystemHealth {
  status: "UP" | "DEGRADED" | "DOWN";
  version?: string;
  timestamp?: string;
  services?: Record<
    string,
    {
      status: "UP" | "DEGRADED" | "DOWN";
      latencyMs?: number;
    }
  >;
}

interface SystemMetrics {
  reservationsLast24h: number;
  activeReservations: number;
  availableAssets: number;
  allocationFailures: number;
}

export function AdminPage() {
  const { user } = useAuth();

  const [health, setHealth] =
    useState<SystemHealth | null>(null);
  const [metrics, setMetrics] =
    useState<SystemMetrics | null>(null);
  const [isLoading, setIsLoading] =
    useState(true);
  const [error, setError] =
    useState<string | null>(null);

  const loadAdminData = useCallback(
    async (signal?: AbortSignal) => {
      setIsLoading(true);
      setError(null);

      try {
        const [healthResponse, metricsResponse] =
          await Promise.all([
            apiClient.get<SystemHealth>(
              "/admin/health",
              { signal },
            ),
            apiClient.get<SystemMetrics>(
              "/admin/metrics",
              { signal },
            ),
          ]);

        if (!signal?.aborted) {
          setHealth(healthResponse);
          setMetrics(metricsResponse);
        }
      } catch (err) {
        if (!signal?.aborted) {
          if (
            err instanceof ApiError &&
            err.status === 403
          ) {
            setError(
              "You do not have permission to access the admin console.",
            );
          } else {
            setError(
              err instanceof Error
                ? err.message
                : "Unable to load administrator data.",
            );
          }
        }
      } finally {
        if (!signal?.aborted) {
          setIsLoading(false);
        }
      }
    },
    [],
  );

  useEffect(() => {
    const controller = new AbortController();

    void loadAdminData(controller.signal);

    return () => controller.abort();
  }, [loadAdminData]);

  if (isLoading) {
    return (
      <Loading
        fullPage
        label="Loading admin console…"
      />
    );
  }

  if (error) {
    return (
      <main className="page">
        <ErrorMessage
          message={error}
          action={
            <Button
              variant="secondary"
              onClick={() =>
                void loadAdminData()
              }
            >
              Retry
            </Button>
          }
        />
      </main>
    );
  }

  return (
    <main className="page">
      <header className="page-header">
        <div>
          <span className="page-header__eyebrow">
            Administration
          </span>

          <h1>System operations</h1>

          <p>
            Operational health and high-level
            platform metrics.
          </p>
        </div>

        <Button
          variant="secondary"
          onClick={() =>
            void loadAdminData()
          }
        >
          Refresh
        </Button>
      </header>

      <section className="metrics-grid">
        <article className="metric-card">
          <span>Reservations / 24h</span>
          <strong>
            {metrics?.reservationsLast24h ?? "—"}
          </strong>
        </article>

        <article className="metric-card">
          <span>Active reservations</span>
          <strong>
            {metrics?.activeReservations ?? "—"}
          </strong>
        </article>

        <article className="metric-card">
          <span>Available assets</span>
          <strong>
            {metrics?.availableAssets ?? "—"}
          </strong>
        </article>

        <article className="metric-card">
          <span>Allocation failures</span>
          <strong>
            {metrics?.allocationFailures ?? "—"}
          </strong>
        </article>
      </section>

      <section className="dashboard-section">
        <div className="section-header">
          <div>
            <h2>Platform health</h2>
            <p>
              Current health reported by the
              platform gateway.
            </p>
          </div>

          <span
            className={`health-badge health-badge--${(
              health?.status ?? "DOWN"
            ).toLowerCase()}`}
          >
            {health?.status ?? "UNKNOWN"}
          </span>
        </div>

        {health?.version && (
          <p>
            Platform version:{" "}
            <strong>{health.version}</strong>
          </p>
        )}

        {health?.timestamp && (
          <p>
            Last checked:{" "}
            {new Date(
              health.timestamp,
            ).toLocaleString()}
          </p>
        )}

        {health?.services &&
          Object.entries(
            health.services,
          ).length > 0 && (
            <div className="table-container">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Service</th>
                    <th>Status</th>
                    <th>Latency</th>
                  </tr>
                </thead>

                <tbody>
                  {Object.entries(
                    health.services,
                  ).map(
                    ([
                      serviceName,
                      service,
                    ]) => (
                      <tr key={serviceName}>
                        <td>{serviceName}</td>
                        <td>
                          <span
                            className={`health-badge health-badge--${service.status.toLowerCase()}`}
                          >
                            {service.status}
                          </span>
                        </td>
                        <td>
                          {service.latencyMs !==
                          undefined
                            ? `${service.latencyMs} ms`
                            : "—"}
                        </td>
                      </tr>
                    ),
                  )}
                </tbody>
              </table>
            </div>
          )}
      </section>

      <section className="dashboard-section">
        <h2>Session</h2>

        <dl className="details-list">
          <div>
            <dt>Authenticated user</dt>
            <dd>{user?.email ?? "Unknown"}</dd>
          </div>

          <div>
            <dt>Role</dt>
            <dd>{user?.role ?? "Unknown"}</dd>
          </div>
        </dl>
      </section>
    </main>
  );
}