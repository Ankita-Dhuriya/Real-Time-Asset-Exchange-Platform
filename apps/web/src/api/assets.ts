// TypeScript implementation placeholder: apps/web/src/api/assets.ts
import type {
  Asset,
  AssetSearchFilters,
  AssetSearchResult,
} from "../types/asset";
import { apiClient } from "./client";

function toQueryString(
  filters: Record<string, string | number | boolean | undefined>,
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

export async function listAssets(
  filters: AssetSearchFilters = {},
  signal?: AbortSignal,
): Promise<AssetSearchResult> {
  return apiClient.get<AssetSearchResult>(
    `/assets${toQueryString(filters as Record<string, string | number | boolean | undefined>)}`,
    { signal },
  );
}

export async function getAsset(
  assetId: string,
  signal?: AbortSignal,
): Promise<Asset> {
  return apiClient.get<Asset>(`/assets/${encodeURIComponent(assetId)}`, {
    signal,
  });
}

export async function createAsset(
  payload: Omit<Asset, "id">,
): Promise<Asset> {
  return apiClient.post<Asset>("/assets", payload);
}

export async function updateAsset(
  assetId: string,
  payload: Partial<Omit<Asset, "id">>,
): Promise<Asset> {
  return apiClient.patch<Asset>(
    `/assets/${encodeURIComponent(assetId)}`,
    payload,
  );
}

export async function deactivateAsset(
  assetId: string,
): Promise<void> {
  return apiClient.post<void>(
    `/assets/${encodeURIComponent(assetId)}/deactivate`,
  );
}