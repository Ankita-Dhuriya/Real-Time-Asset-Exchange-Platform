// TypeScript implementation placeholder: apps/web/src/api/pricing.ts
import type {
  PriceQuote,
  PricingRequest,
} from "../types/pricing";
import { apiClient } from "./client";

export async function getPriceQuote(
  request: PricingRequest,
  signal?: AbortSignal,
): Promise<PriceQuote> {
  return apiClient.post<PriceQuote>(
    "/pricing/quote",
    request,
    { signal },
  );
}

export async function getAssetPriceQuote(
  assetId: string,
  startTime: string,
  endTime: string,
  quantity: number,
  signal?: AbortSignal,
): Promise<PriceQuote> {
  return getPriceQuote(
    {
      assetId,
      startTime,
      endTime,
      quantity,
    },
    signal,
  );
}