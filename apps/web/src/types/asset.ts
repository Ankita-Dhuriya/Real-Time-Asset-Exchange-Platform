// TypeScript implementation placeholder: apps/web/src/types/asset.ts
export type AssetId = string;

export type AssetStatus =
  | "AVAILABLE"
  | "RESERVED"
  | "ALLOCATED"
  | "IN_USE"
  | "MAINTENANCE"
  | "UNAVAILABLE"
  | "RETIRED";

export type AssetCategory =
  | "VEHICLE"
  | "DRONE"
  | "EQUIPMENT"
  | "COMPUTE"
  | "STORAGE"
  | "INDUSTRIAL"
  | "OTHER";

export interface AssetLocation {
  readonly latitude: number;
  readonly longitude: number;
  readonly region?: string;
  readonly zone?: string;
}

export interface AssetCapacity {
  readonly total: number;
  readonly available: number;
  readonly reserved: number;
  readonly allocated: number;
}

export interface Asset {
  readonly id: AssetId;
  readonly externalReference?: string;
  readonly name: string;
  readonly category: AssetCategory;
  readonly status: AssetStatus;
  readonly location?: AssetLocation;
  readonly capacity: AssetCapacity;
  readonly attributes: Readonly<Record<string, string | number | boolean>>;
  readonly createdAt: string;
  readonly updatedAt: string;
  readonly version: number;
}

export interface AssetSummary {
  readonly id: AssetId;
  readonly name: string;
  readonly category: AssetCategory;
  readonly status: AssetStatus;
  readonly availableCapacity: number;
}

export interface AssetSearchFilters {
  readonly query?: string;
  readonly category?: AssetCategory;
  readonly status?: AssetStatus;
  readonly region?: string;
  readonly availableOnly?: boolean;
  readonly page?: number;
  readonly pageSize?: number;
}

export interface AssetSearchResult {
  readonly items: readonly AssetSummary[];
  readonly page: number;
  readonly pageSize: number;
  readonly totalItems: number;
  readonly totalPages: number;
}