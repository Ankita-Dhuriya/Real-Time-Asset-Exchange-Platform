// TypeScript implementation placeholder: apps/web/src/hooks/useAvailability.ts
import {
  useCallback,
  useEffect,
  useState,
} from "react";
import { apiClient } from "../api/client";

export interface AvailabilityResult {
  assetId: string;
  requestedQuantity: number;
  availableQuantity: number;
  available: boolean;
  checkedAt: string;
}

export interface AvailabilityRequest {
  assetId: string;
  startTime: string;
  endTime: string;
  quantity: number;
}

export function useAvailability(
  request?: AvailabilityRequest,
) {
  const [result, setResult] =
    useState<AvailabilityResult | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const check = useCallback(
    async (
      overrideRequest?: AvailabilityRequest,
      signal?: AbortSignal,
    ) => {
      const payload = overrideRequest ?? request;

      if (!payload) {
        setResult(null);
        return;
      }

      setIsLoading(true);
      setError(null);

      try {
        const response =
          await apiClient.post<AvailabilityResult>(
            "/availability/check",
            payload,
            { signal },
          );

        if (!signal?.aborted) {
          setResult(response);
        }

        return response;
      } catch (err) {
        if (!signal?.aborted) {
          setError(
            err instanceof Error
              ? err.message
              : "Unable to check availability.",
          );
        }

        throw err;
      } finally {
        if (!signal?.aborted) {
          setIsLoading(false);
        }
      }
    },
    [request],
  );

  useEffect(() => {
    if (!request) {
      setResult(null);
      return;
    }

    const controller = new AbortController();

    void check(undefined, controller.signal).catch(() => {
      // State is already updated by the hook.
    });

    return () => controller.abort();
  }, [check, request]);

  return {
    result,
    isLoading,
    error,
    check,
  };
}