// TypeScript implementation placeholder: apps/web/src/hooks/useAssets.ts
import {
  useCallback,
  useEffect,
  useState,
} from "react";
import {
  getAsset,
  listAssets,
} from "../api/assets";
import type {
  Asset,
  AssetSearchFilters,
} from "../types/asset";

export function useAssets(
  filters: AssetSearchFilters = {},
) {
  const [assets, setAssets] = useState<Asset[]>([]);
  const [total, setTotal] = useState(0);
  const [hasNext, setHasNext] = useState(false);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(async (signal?: AbortSignal) => {
    setIsLoading(true);
    setError(null);

    try {
      const result = await listAssets(filters, signal);

      if (!signal?.aborted) {
        setAssets(result.items);
        setTotal(result.total);
        setHasNext(result.hasNext);
      }
    } catch (err) {
      if (!signal?.aborted) {
        setError(
          err instanceof Error
            ? err.message
            : "Unable to load assets.",
        );
      }
    } finally {
      if (!signal?.aborted) {
        setIsLoading(false);
      }
    }
  }, [filters]);

  useEffect(() => {
    const controller = new AbortController();
    void load(controller.signal);

    return () => controller.abort();
  }, [load]);

  return {
    assets,
    total,
    hasNext,
    isLoading,
    error,
    reload: () => load(),
  };
}

export function useAsset(assetId?: string) {
  const [asset, setAsset] = useState<Asset | null>(null);
  const [isLoading, setIsLoading] = useState(Boolean(assetId));
  const [error, setError] = useState<string | null>(null);

  const load = useCallback(
    async (signal?: AbortSignal) => {
      if (!assetId) {
        setAsset(null);
        setIsLoading(false);
        return;
      }

      setIsLoading(true);
      setError(null);

      try {
        const result = await getAsset(assetId, signal);

        if (!signal?.aborted) {
          setAsset(result);
        }
      } catch (err) {
        if (!signal?.aborted) {
          setError(
            err instanceof Error
              ? err.message
              : "Unable to load asset.",
          );
        }
      } finally {
        if (!signal?.aborted) {
          setIsLoading(false);
        }
      }
    },
    [assetId],
  );

  useEffect(() => {
    const controller = new AbortController();
    void load(controller.signal);

    return () => controller.abort();
  }, [load]);

  return {
    asset,
    isLoading,
    error,
    reload: () => load(),
  };
}