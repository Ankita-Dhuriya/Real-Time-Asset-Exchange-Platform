import { create } from "zustand";

import type {
  CreateReservationRequest,
  Reservation,
  ReservationId,
  ReservationStatus,
} from "../types/reservation";

interface ReservationState {
  readonly reservations: readonly Reservation[];
  readonly selectedReservationId: ReservationId | null;

  readonly isLoading: boolean;
  readonly error: string | null;

  setReservations: (
    reservations: readonly Reservation[],
  ) => void;

  addReservation: (
    reservation: Reservation,
  ) => void;

  updateReservation: (
    reservation: Reservation,
  ) => void;

  removeReservation: (
    reservationId: ReservationId,
  ) => void;

  selectReservation: (
    reservationId: ReservationId | null,
  ) => void;

  setLoading: (
    isLoading: boolean,
  ) => void;

  setError: (
    error: string | null,
  ) => void;

  clear: () => void;
}

export const useReservationStore = create<ReservationState>(
  (set) => ({
    reservations: [],
    selectedReservationId: null,
    isLoading: false,
    error: null,

    setReservations: (reservations) => {
      set({
        reservations: [...reservations],
        error: null,
      });
    },

    addReservation: (reservation) => {
      set((state) => {
        const alreadyExists = state.reservations.some(
          (existing) => existing.id === reservation.id,
        );

        if (alreadyExists) {
          return state;
        }

        return {
          reservations: [
            ...state.reservations,
            reservation,
          ],
          error: null,
        };
      });
    },

    updateReservation: (reservation) => {
      set((state) => {
        const index = state.reservations.findIndex(
          (existing) => existing.id === reservation.id,
        );

        if (index === -1) {
          return state;
        }

        const nextReservations = [...state.reservations];
        nextReservations[index] = reservation;

        return {
          reservations: nextReservations,
          error: null,
        };
      });
    },

    removeReservation: (reservationId) => {
      set((state) => ({
        reservations: state.reservations.filter(
          (reservation) => reservation.id !== reservationId,
        ),
        selectedReservationId:
          state.selectedReservationId === reservationId
            ? null
            : state.selectedReservationId,
      }));
    },

    selectReservation: (reservationId) => {
      set({
        selectedReservationId: reservationId,
      });
    },

    setLoading: (isLoading) => {
      set({
        isLoading,
      });
    },

    setError: (error) => {
      set({
        error,
      });
    },

    clear: () => {
      set({
        reservations: [],
        selectedReservationId: null,
        isLoading: false,
        error: null,
      });
    },
  }),
);

/**
 * Type-level helper used by reservation UI/API integrations.
 *
 * Keeping this validation near the client state boundary prevents
 * obviously invalid requests from being dispatched accidentally.
 * The backend remains authoritative for all business validation.
 */
export function validateCreateReservationRequest(
  request: CreateReservationRequest,
): string | null {
  if (!request.assetId.trim()) {
    return "Asset ID is required.";
  }

  if (!Number.isInteger(request.quantity) || request.quantity <= 0) {
    return "Reservation quantity must be a positive integer.";
  }

  const startAt = Date.parse(request.startAt);
  const endAt = Date.parse(request.endAt);

  if (Number.isNaN(startAt) || Number.isNaN(endAt)) {
    return "Reservation start and end times must be valid timestamps.";
  }

  if (endAt <= startAt) {
    return "Reservation end time must be after the start time.";
  }

  return null;
}

export function isTerminalReservationStatus(
  status: ReservationStatus,
): boolean {
  return (
    status === "CANCELLED" ||
    status === "EXPIRED" ||
    status === "REJECTED" ||
    status === "COMPLETED"
  );
}// TypeScript implementation placeholder: apps/web/src/stores/reservationStore.ts
