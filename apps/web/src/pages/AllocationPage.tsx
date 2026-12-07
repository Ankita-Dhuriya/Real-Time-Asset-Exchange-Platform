// TypeScript implementation placeholder: apps/web/src/pages/AllocationPage.tsx
import { useCallback, useEffect, useState } from "react";
import {
  getAllocation,
  listAllocations,
  releaseAllocation,
} from "../api/allocations";
import type {
  Allocation,
  AllocationStatus,
} from "../types/allocation";
import { Loading } from "../components/common/Loading";
import { ErrorMessage } from "../components/common/ErrorMessage";
import { EmptyState } from "../components/common/EmptyState";
import { Button } from "../components/common/Button";

const statusLabels: Record<
  AllocationStatus,
  string
> = {
  PENDING: "Pending",
  ACTIVE: "Active",
  RELEASED: "Released",
  EXPIRED: "Expired",
  FAILED: "Failed",
};

function formatDateTime(value: string) {
  const date = new Date(value);

  if (Number.isNaN(date.getTime())) {
    return value;
  }

  return new Intl.DateTimeFormat(undefined, {
    dateStyle: "medium",
    timeStyle: "short",
  }).format(date);
}

export function AllocationPage() {
  const [allocations, setAllocations] =
    useState<Allocation[]>([]);
  const [isLoading, setIsLoading] =
    useState(true);
  const [isReleasing, setIsReleasing] =
    useState<string | null>(null);
  const [error, setError] =
    useState<string | null>(null);

  const load = useCallback(
    async (signal?: AbortSignal) => {
      setIsLoading(true);
      setError(null);

      try {
        const result =
          await listAllocations(
            {
              page: 0,
              pageSize: 50,
            },
            signal,
          );

        if (!signal?.aborted) {
          setAllocations(result.items);
        }
      } catch (err) {
        if (!signal?.aborted) {
          setError(
            err instanceof Error
              ? err.message
              : "Unable to load allocations.",
          );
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

    void load(controller.signal);

    return () => controller.abort();
  }, [load]);

  const handleRelease = async (
    allocation: Allocation,
  ) => {
    setIsReleasing(allocation.id);
    setError(null);

    try {
      const updated =
        await releaseAllocation(
          allocation.id,
        );

      setAllocations((current) =>
        current.map((item) =>
          item.id === updated.id
            ? updated
            : item,
        ),
      );
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : "Unable to release allocation.",
      );
    } finally {
      setIsReleasing(null);
    }
  };

  const handleRefresh = async () => {
    await load();
  };

  if (isLoading) {
    return (
      <Loading
        fullPage
        label="Loading allocations…"
      />
    );
  }

  return (
    <main className="page">
      <header className="page-header">
        <div>
          <span className="page-header__eyebrow">
            Operations
          </span>

          <h1>Allocations</h1>

          <p>
            Monitor capacity allocations created
            by the reservation workflow.
          </p>
        </div>

        <Button
          variant="secondary"
          onClick={handleRefresh}
        >
          Refresh
        </Button>
      </header>

      {error && (
        <ErrorMessage
          message={error}
        />
      )}

      {allocations.length === 0 ? (
        <EmptyState
          title="No allocations"
          description="Capacity allocations will appear here when reservations enter the allocation workflow."
        />
      ) : (
        <section className="table-container">
          <table className="data-table">
            <thead>
              <tr>
                <th>Allocation</th>
                <th>Asset</th>
                <th>Quantity</th>
                <th>Status</th>
                <th>Created</th>
                <th>Expires</th>
                <th />
              </tr>
            </thead>

            <tbody>
              {allocations.map((allocation) => (
                <tr key={allocation.id}>
                  <td>
                    <code>{allocation.id}</code>
                  </td>

                  <td>{allocation.assetId}</td>

                  <td>
                    {allocation.quantity}
                  </td>

                  <td>
                    <span
                      className={`allocation-status allocation-status--${allocation.status.toLowerCase()}`}
                    >
                      {
                        statusLabels[
                          allocation.status
                        ]
                      }
                    </span>
                  </td>

                  <td>
                    {formatDateTime(
                      allocation.createdAt,
                    )}
                  </td>

                  <td>
                    {formatDateTime(
                      allocation.expiresAt,
                    )}
                  </td>

                  <td>
                    {allocation.status ===
                      "ACTIVE" && (
                      <Button
                        variant="danger"
                        loading={
                          isReleasing ===
                          allocation.id
                        }
                        onClick={() =>
                          void handleRelease(
                            allocation,
                          )
                        }
                      >
                        Release
                      </Button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </section>
      )}
    </main>
  );
}