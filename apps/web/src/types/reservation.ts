// TypeScript implementation placeholder: apps/web/src/types/reservation.ts
import type { AssetId } from "./asset";

export type ReservationId = string;

export type ReservationStatus =
  | "PENDING"
  | "CONFIRMED"
  | "CANCELLED"
  | "EXPIRED"
  | "REJECTED"
  | "COMPLETED";

export interface Reservation {
  readonly id: ReservationId;
  readonly assetId: AssetId;
  readonly userId: string;
  readonly quantity: number;
  readonly status: ReservationStatus;

  /**
   * The timestamp until which a pending reservation may retain
   * temporary capacity.
   */
  readonly expiresAt?: string;

  readonly startAt: string;
  readonly endAt: string;

  readonly createdAt: string;
  readonly updatedAt: string;

  /**
   * Optimistic concurrency version.
   */
  readonly version: number;
}

export interface CreateReservationRequest {
  readonly assetId: AssetId;
  readonly quantity: number;
  readonly startAt: string;
  readonly endAt: string;
}

export interface CancelReservationRequest {
  readonly reason?: string;
}

export interface ReservationSearchFilters {
  readonly status?: ReservationStatus;
  readonly assetId?: AssetId;
  readonly userId?: string;
  readonly from?: string;
  readonly to?: string;
  readonly page?: number;
  readonly pageSize?: number;
}

export interface ReservationListResult {
  readonly items: readonly Reservation[];
  readonly page: number;
  readonly pageSize: number;
  readonly totalItems: number;
  readonly totalPages: number;
}