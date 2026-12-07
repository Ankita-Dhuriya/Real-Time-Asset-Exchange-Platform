// TypeScript implementation placeholder: apps/web/src/hooks/usePricing.ts
import {
  useCallback,
  useEffect,
  useState,
} from "react";
import {
  getPriceQuote,
} from "../api/pricing";
import type {
  PriceQuote,
  PricingRequest,
} from "../types/pricing";

export function usePricing(
  request?: PricingRequest,
) {
  const [quote, setQuote] =
    useState<PriceQuote | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const calculate = useCallback(
    async (
      override?: PricingRequest,
      signal?: AbortSignal,
    ) => {
      const payload = override ?? request;

      if (!payload) {
        setQuote(null);
        return;
      }

      setIsLoading(true);
      setError(null);

      try {
        const result = await getPriceQuote(
          payload,
          signal,
        );

        if (!signal?.aborted) {
          setQuote(result);
        }

        return result;
      } catch (err) {
        if (!signal?.aborted) {
          setError(
            err instanceof Error
              ? err.message
              : "Unable to calculate pricing.",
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
      setQuote(null);
      return;
    }

    const controller = new AbortController();

    void calculate(undefined, controller.signal).catch(() => {
      // State is already updated by the hook.
    });

    return () => controller.abort();
  }, [calculate, request]);

  return {
    quote,
    isLoading,
    error,
    calculate,
  };
}