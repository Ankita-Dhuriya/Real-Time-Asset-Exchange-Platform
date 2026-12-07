// TypeScript implementation placeholder: apps/web/src/api/marketplace.ts
import type { Asset } from "../types/asset";
import type { PriceQuote } from "../types/pricing";
import { apiClient } from "./client";

export interface MarketplaceSearchRequest {
  query?: string;
  category?: string;
  location?: string;
  startTime?: string;
  endTime?: string;
  quantity?: number;
  page?: number;
  pageSize?: number;
}

export interface MarketplaceSearchResult {
  items: Asset[];
  total: number;
  page: number;
  pageSize: number;
  hasNext: boolean;
}

export interface MarketplaceListing {
  asset: Asset;
  currentQuote?: PriceQuote;
  availableQuantity: number;
}

export async function searchMarketplace(
  request: MarketplaceSearchRequest,
  signal?: AbortSignal,
): Promise<MarketplaceSearchResult> {
  const params = new URLSearchParams();

  Object.entries(request).forEach(([key, value]) => {
    if (value !== undefined && value !== "") {
      params.set(key, String(value));
    }
  });

  return apiClient.get<MarketplaceSearchResult>(
    `/marketplace/search?${params.toString()}`,
    { signal },
  );
}

export async function getMarketplaceListing(
  assetId: string,
  signal?: AbortSignal,
): Promise<MarketplaceListing> {
  return apiClient.get<MarketplaceListing>(
    `/marketplace/listings/${encodeURIComponent(assetId)}`,
    { signal },
  );
}