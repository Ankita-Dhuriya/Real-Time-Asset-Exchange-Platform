// TypeScript implementation placeholder: apps/web/src/types/pricing.ts
import type { AssetId } from "./asset";

export type PriceCurrency = "INR" | "USD" | "EUR";

export type PricingSource =
  | "BASE_RATE"
  | "DEMAND"
  | "UTILIZATION"
  | "PROMOTION"
  | "POLICY"
  | "AI_FORECAST";

export interface Money {
  readonly amount: number;
  readonly currency: PriceCurrency;
}

export interface PricingComponent {
  readonly source: PricingSource;
  readonly multiplier: number;
  readonly amount: Money;
  readonly description?: string;
}

export interface PriceQuote {
  readonly quoteId: string;
  readonly assetId: AssetId;

  readonly subtotal: Money;
  readonly adjustments: readonly PricingComponent[];
  readonly total: Money;

  readonly validFrom: string;
  readonly validUntil: string;

  readonly generatedAt: string;

  /**
   * Version identifies the pricing-policy/model configuration used
   * to produce the quote.
   */
  readonly pricingVersion: string;
}

export interface PricingRequest {
  readonly assetId: AssetId;
  readonly quantity: number;
  readonly startAt: string;
  readonly endAt: string;
}

export interface PricingContext {
  readonly demandIndex?: number;
  readonly utilizationIndex?: number;
  readonly forecastDemand?: number;
}