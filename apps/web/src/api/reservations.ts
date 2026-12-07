// TypeScript implementation placeholder: apps/web/src/api/reservations.ts
import type {
  CreateReservationRequest,
  Reservation,
  ReservationListResult,
  ReservationSearchFilters,
} from "../types/reservation";
import { apiClient } from "./client";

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

export async function listReservations(
  filters: ReservationSearchFilters = {},
  signal?: AbortSignal,
): Promise<ReservationListResult> {
  return apiClient.get<ReservationListResult>(
    `/reservations${buildQuery(filters)}`,
    { signal },
  );
}

export async function getReservation(
  reservationId: string,
  signal?: AbortSignal,
): Promise<Reservation> {
  return apiClient.get<Reservation>(
    `/reservations/${encodeURIComponent(reservationId)}`,
    { signal },
  );
}

export async function createReservation(
  payload: CreateReservationRequest,
  idempotencyKey: string,
): Promise<Reservation> {
  return apiClient.post<Reservation>(
    "/reservations",
    payload,
    {
      headers: {
        "Idempotency-Key": idempotencyKey,
      },
    },
  );
}

export async function cancelReservation(
  reservationId: string,
  reason?: string,
): Promise<Reservation> {
  return apiClient.post<Reservation>(
    `/reservations/${encodeURIComponent(reservationId)}/cancel`,
    reason ? { reason } : undefined,
  );
}