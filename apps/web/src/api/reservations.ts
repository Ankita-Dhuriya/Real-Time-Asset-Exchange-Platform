import type {
  CreateReservationRequest,
  Reservation,
  ReservationListResult,
  ReservationSearchFilters,
} from "../types/reservation";
import {
  ApiError,
  SessionExpiredError,
  apiClient,
  isSessionExpiredError,
} from "./client";

function buildQuery(
  filters: ReservationSearchFilters = {},
): string {
  const params = new URLSearchParams();

  Object.entries(filters).forEach(([key, value]) => {
    if (value !== undefined && value !== "") {
      params.set(key, String(value));
    }
  });

  const query = params.toString();
  return query ? `?${query}` : "";
}

function toReservationApiError(
  err: unknown,
  fallbackMessage: string,
): Error {
  if (isSessionExpiredError(err)) {
    return err instanceof SessionExpiredError
      ? err
      : new SessionExpiredError(
          err instanceof Error && err.message
            ? err.message
            : "Your session has expired. Please sign in again.",
          err instanceof ApiError
            ? {
                code: err.code,
                details: err.details,
                requestId: err.requestId,
              }
            : undefined,
        );
  }

  if (err instanceof ApiError) {
    return new ApiError(
      err.message || fallbackMessage,
      err.status,
      {
        code: err.code,
        details: err.details,
        requestId: err.requestId,
      },
    );
  }

  if (err instanceof Error) {
    return err;
  }

  return new Error(fallbackMessage);
}

export async function listReservations(
  filters: ReservationSearchFilters = {},
  signal?: AbortSignal,
): Promise<ReservationListResult> {
  try {
    return await apiClient.get<ReservationListResult>(
      `/reservations${buildQuery(filters)}`,
      { signal },
    );
  } catch (err) {
    throw toReservationApiError(
      err,
      "Unable to load reservations.",
    );
  }
}

export async function getReservation(
  reservationId: string,
  signal?: AbortSignal,
): Promise<Reservation> {
  if (!reservationId.trim()) {
    throw new ApiError("Reservation ID is required.", 400, {
      code: "INVALID_RESERVATION_ID",
    });
  }

  try {
    return await apiClient.get<Reservation>(
      `/reservations/${encodeURIComponent(reservationId)}`,
      { signal },
    );
  } catch (err) {
    throw toReservationApiError(
      err,
      "Unable to fetch reservation details.",
    );
  }
}

export async function createReservation(
  payload: CreateReservationRequest,
  idempotencyKey: string,
): Promise<Reservation> {
  if (!idempotencyKey.trim()) {
    throw new ApiError("Idempotency key is required.", 400, {
      code: "MISSING_IDEMPOTENCY_KEY",
    });
  }

  try {
    return await apiClient.post<Reservation>(
      "/reservations",
      payload,
      {
        headers: {
          "Idempotency-Key": idempotencyKey,
        },
      },
    );
  } catch (err) {
    throw toReservationApiError(
      err,
      "Unable to create reservation.",
    );
  }
}

export async function cancelReservation(
  reservationId: string,
  reason?: string,
): Promise<Reservation> {
  if (!reservationId.trim()) {
    throw new ApiError("Reservation ID is required.", 400, {
      code: "INVALID_RESERVATION_ID",
    });
  }

  try {
    return await apiClient.post<Reservation>(
      `/reservations/${encodeURIComponent(reservationId)}/cancel`,
      reason ? { reason } : undefined,
    );
  } catch (err) {
    throw toReservationApiError(
      err,
      "Unable to cancel reservation.",
    );
  }
}