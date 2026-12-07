// TypeScript implementation placeholder: apps/web/src/types/allocation.ts
import type { AssetId } from "./asset";
import type { ReservationId } from "./reservation";

export type AllocationId = string;

export type AllocationStatus =
  | "PENDING"
  | "ALLOCATED"
  | "REASSIGNMENT_REQUIRED"
  | "RELEASED"
  | "FAILED"
  | "CANCELLED";

export interface Allocation {
  readonly id: AllocationId;
  readonly reservationId: ReservationId;
  readonly assetId: AssetId;
  readonly quantity: number;
  readonly status: AllocationStatus;

  readonly allocatedAt?: string;
  readonly releasedAt?: string;

  readonly reason?: string;

  readonly createdAt: string;
  readonly updatedAt: string;

  readonly version: number;
}

export interface AllocationSummary {
  readonly id: AllocationId;
  readonly reservationId: ReservationId;
  readonly assetId: AssetId;
  readonly status: AllocationStatus;
  readonly quantity: number;
}

export interface AllocationSearchFilters {
  readonly status?: AllocationStatus;
  readonly reservationId?: ReservationId;
  readonly assetId?: AssetId;
  readonly page?: number;
  readonly pageSize?: number;
}

export interface AllocationListResult {
  readonly items: readonly AllocationSummary[];
  readonly page: number;
  readonly pageSize: number;
  readonly totalItems: number;
  readonly totalPages: number;
}