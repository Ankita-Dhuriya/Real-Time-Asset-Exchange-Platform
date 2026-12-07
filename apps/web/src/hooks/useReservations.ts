import {
  useCallback,
  useEffect,
  useMemo,
  useState,
} from "react";
import {
  ApiError,
  isSessionExpiredError,
  onSessionExpired,
  setAccessToken,
} from "../api/client";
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

export interface ReservationUiError {
  message: string;
  code?: string;
  requestId?: string;
  status?: number;
  isSessionExpired: boolean;
}

function formatUiError(
  err: unknown,
  fallbackMessage: string,
): ReservationUiError {
  const expired = isSessionExpiredError(err);
  if (err instanceof ApiError) {
    return {
      message: expired
        ? "Your session has expired. Please sign in again to continue."
        : err.message || fallbackMessage,
      code: err.code,
      requestId: err.requestId,
      status: err.status,
      isSessionExpired: expired,
    };
  }

  return {
    message: expired
      ? "Your session has expired. Please sign in again to continue."
      : err instanceof Error && err.message
        ? err.message
        : fallbackMessage,
    isSessionExpired: expired,
  };
}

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
  const [errorDetail, setErrorDetail] = useState<ReservationUiError | null>(
    null,
  );
  const [isSessionExpired, setIsSessionExpired] = useState(false);

  const stableFilters = useMemo(
    () => filters,
    [JSON.stringify(filters)],
  );

  useEffect(() => {
    return onSessionExpired((sessionError) => {
      setIsSessionExpired(true);
      const formatted = formatUiError(
        sessionError,
        "Your session has expired. Please sign in again.",
      );
      setErrorDetail(formatted);
      setError(formatted.message);
    });
  }, []);

  const clearError = useCallback(() => {
    setError(null);
    setErrorDetail(null);
  }, []);

  const resetSessionExpired = useCallback(() => {
    setAccessToken(null);
    setIsSessionExpired(false);
    clearError();
  }, [clearError]);

  const load = useCallback(
    async (signal?: AbortSignal) => {
      setIsLoading(true);
      clearError();

      try {
        const result = await listReservations(
          stableFilters,
          signal,
        );

        if (!signal?.aborted) {
          setIsSessionExpired(false);
          setReservations(result.items);
        }

        return result;
      } catch (err) {
        if (err instanceof DOMException && err.name === "AbortError") {
          return undefined;
        }
        if (!signal?.aborted) {
          const formatted = formatUiError(
            err,
            "Unable to load reservations.",
          );
          if (formatted.isSessionExpired) {
            setIsSessionExpired(true);
          }
          setErrorDetail(formatted);
          setError(formatted.message);
        }
        return undefined;
      } finally {
        if (!signal?.aborted) {
          setIsLoading(false);
        }
      }
    },
    [stableFilters, setReservations, clearError],
  );

  useEffect(() => {
    const controller = new AbortController();
    void load(controller.signal);

    return () => controller.abort();
  }, [load]);

  const create = useCallback(
    async (payload: CreateReservationRequest) => {
      setIsMutating(true);
      clearError();

      try {
        const reservation = await createReservation(
          payload,
          crypto.randomUUID(),
        );

        setIsSessionExpired(false);
        addReservation(reservation);
        return reservation;
      } catch (err) {
        const formatted = formatUiError(
          err,
          "Unable to create reservation.",
        );
        if (formatted.isSessionExpired) {
          setIsSessionExpired(true);
        }
        setErrorDetail(formatted);
        setError(formatted.message);
        throw err;
      } finally {
        setIsMutating(false);
      }
    },
    [addReservation, clearError],
  );

  const cancel = useCallback(
    async (reservation: Reservation, reason?: string) => {
      setIsMutating(true);
      clearError();

      try {
        const updated = await cancelReservation(
          reservation.id,
          reason,
        );

        setIsSessionExpired(false);
        updateReservation(updated);
        return updated;
      } catch (err) {
        const formatted = formatUiError(
          err,
          "Unable to cancel reservation.",
        );
        if (formatted.isSessionExpired) {
          setIsSessionExpired(true);
        }
        setErrorDetail(formatted);
        setError(formatted.message);
        throw err;
      } finally {
        setIsMutating(false);
      }
    },
    [updateReservation, clearError],
  );

  return {
    reservations,
    isLoading,
    isMutating,
    error,
    errorDetail,
    isSessionExpired,
    create,
    cancel,
    clearError,
    resetSessionExpired,
    reload: () => load(),
  };
}