// TypeScript implementation placeholder: apps/web/src/hooks/useReservations.ts
import {
  useCallback,
  useEffect,
  useMemo,
  useState,
} from "react";
import {
  cancelReservation,
  createReservation,
  listReservations,
} from "../api/reservations";
import type {
  CreateReservationRequest,
  Reservation,
  ReservationSearchFilters,
} from "../types/reservation";
import { useReservationStore } from "../stores/reservationStore";

export function useReservations(
  filters: ReservationSearchFilters = {},
) {
  const {
    reservations,
    setReservations,
    addReservation,
    updateReservation,
  } = useReservationStore();

  const [isLoading, setIsLoading] = useState(true);
  const [isMutating, setIsMutating] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const stableFilters = useMemo(
    () => filters,
    [JSON.stringify(filters)],
  );

  const load = useCallback(
    async (signal?: AbortSignal) => {
      setIsLoading(true);
      setError(null);

      try {
        const result = await listReservations(
          stableFilters,
          signal,
        );

        if (!signal?.aborted) {
          setReservations(result.items);
        }

        return result;
      } catch (err) {
        if (!signal?.aborted) {
          setError(
            err instanceof Error
              ? err.message
              : "Unable to load reservations.",
          );
        }
      } finally {
        if (!signal?.aborted) {
          setIsLoading(false);
        }
      }
    },
    [stableFilters, setReservations],
  );

  useEffect(() => {
    const controller = new AbortController();
    void load(controller.signal);

    return () => controller.abort();
  }, [load]);

  const create = useCallback(
    async (payload: CreateReservationRequest) => {
      setIsMutating(true);
      setError(null);

      try {
        const reservation = await createReservation(
          payload,
          crypto.randomUUID(),
        );

        addReservation(reservation);
        return reservation;
      } catch (err) {
        setError(
          err instanceof Error
            ? err.message
            : "Unable to create reservation.",
        );
        throw err;
      } finally {
        setIsMutating(false);
      }
    },
    [addReservation],
  );

  const cancel = useCallback(
    async (reservation: Reservation, reason?: string) => {
      setIsMutating(true);
      setError(null);

      try {
        const updated = await cancelReservation(
          reservation.id,
          reason,
        );

        updateReservation(updated);
        return updated;
      } catch (err) {
        setError(
          err instanceof Error
            ? err.message
            : "Unable to cancel reservation.",
        );
        throw err;
      } finally {
        setIsMutating(false);
      }
    },
    [updateReservation],
  );

  return {
    reservations,
    isLoading,
    isMutating,
    error,
    create,
    cancel,
    reload: () => load(),
  };
}