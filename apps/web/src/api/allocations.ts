// TypeScript implementation placeholder: apps/web/src/api/allocations.ts
import type {
  Allocation,
  AllocationListResult,
  AllocationSearchFilters,
} from "../types/allocation";
import { apiClient } from "./client";

function buildQuery(
  filters: AllocationSearchFilters = {},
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

export async function listAllocations(
  filters: AllocationSearchFilters = {},
  signal?: AbortSignal,
): Promise<AllocationListResult> {
  return apiClient.get<AllocationListResult>(
    `/allocations${buildQuery(filters)}`,
    { signal },
  );
}

export async function getAllocation(
  allocationId: string,
  signal?: AbortSignal,
): Promise<Allocation> {
  return apiClient.get<Allocation>(
    `/allocations/${encodeURIComponent(allocationId)}`,
    { signal },
  );
}

export async function releaseAllocation(
  allocationId: string,
): Promise<Allocation> {
  return apiClient.post<Allocation>(
    `/allocations/${encodeURIComponent(allocationId)}/release`,
  );
}