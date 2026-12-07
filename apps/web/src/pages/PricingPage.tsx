// TypeScript implementation placeholder: apps/web/src/pages/PricingPage.tsx
import {
  FormEvent,
  useMemo,
  useState,
} from "react";
import { Link } from "react-router-dom";
import { usePricing } from "../hooks/usePricing";
import type { PricingRequest } from "../types/pricing";
import { Button } from "../components/common/Button";
import { ErrorMessage } from "../components/common/ErrorMessage";

export function PricingPage() {
  const [assetId, setAssetId] = useState("");
  const [startTime, setStartTime] =
    useState("");
  const [endTime, setEndTime] =
    useState("");
  const [quantity, setQuantity] =
    useState(1);

  const [request, setRequest] =
    useState<PricingRequest | undefined>();

  const pricing = usePricing(request);

  const quoteComponents = useMemo(
    () =>
      pricing.quote?.components ?? [],
    [pricing.quote],
  );

  const handleSubmit = (
    event: FormEvent<HTMLFormElement>,
  ) => {
    event.preventDefault();

    const start = new Date(startTime);
    const end = new Date(endTime);

    if (
      !assetId.trim() ||
      Number.isNaN(start.getTime()) ||
      Number.isNaN(end.getTime()) ||
      end <= start ||
      quantity < 1
    ) {
      return;
    }

    setRequest({
      assetId: assetId.trim(),
      startTime: start.toISOString(),
      endTime: end.toISOString(),
      quantity,
    });
  };

  return (
    <main className="page">
      <header className="page-header">
        <div>
          <span className="page-header__eyebrow">
            Pricing
          </span>

          <h1>Calculate a price quote</h1>

          <p>
            Preview the pricing components used
            for an asset reservation.
          </p>
        </div>
      </header>

      <div className="details-grid">
        <section className="dashboard-section">
          <form
            className="pricing-form"
            onSubmit={handleSubmit}
          >
            <div className="form-field">
              <label htmlFor="pricing-asset">
                Asset ID
              </label>

              <input
                id="pricing-asset"
                value={assetId}
                onChange={(event) =>
                  setAssetId(event.target.value)
                }
                placeholder="asset-123"
                required
              />
            </div>

            <div className="form-field">
              <label htmlFor="pricing-start">
                Start time
              </label>

              <input
                id="pricing-start"
                type="datetime-local"
                value={startTime}
                onChange={(event) =>
                  setStartTime(
                    event.target.value,
                  )
                }
                required
              />
            </div>

            <div className="form-field">
              <label htmlFor="pricing-end">
                End time
              </label>

              <input
                id="pricing-end"
                type="datetime-local"
                value={endTime}
                onChange={(event) =>
                  setEndTime(
                    event.target.value,
                  )
                }
                required
              />
            </div>

            <div className="form-field">
              <label htmlFor="pricing-quantity">
                Quantity
              </label>

              <input
                id="pricing-quantity"
                type="number"
                min={1}
                step={1}
                value={quantity}
                onChange={(event) =>
                  setQuantity(
                    Number(event.target.value),
                  )
                }
                required
              />
            </div>

            <Button
              type="submit"
              loading={pricing.isLoading}
            >
              Calculate quote
            </Button>
          </form>
        </section>

        <section className="dashboard-section">
          <h2>Quote</h2>

          {pricing.error && (
            <ErrorMessage
              message={pricing.error}
              title="Pricing unavailable"
            />
          )}

          {!pricing.quote &&
            !pricing.isLoading && (
              <p>
                Enter reservation parameters to
                calculate a quote.
              </p>
            )}

          {pricing.quote && (
            <div className="quote-panel">
              <div className="quote-panel__total">
                <span>Total</span>
                <strong>
                  {pricing.quote.total.amount.toLocaleString(
                    undefined,
                    {
                      minimumFractionDigits: 2,
                      maximumFractionDigits: 2,
                    },
                  )}{" "}
                  {pricing.quote.total.currency}
                </strong>
              </div>

              <div className="quote-panel__components">
                {quoteComponents.map(
                  (component) => (
                    <div
                      key={component.name}
                      className="quote-line"
                    >
                      <span>
                        {component.name}
                      </span>

                      <strong>
                        {component.amount.toLocaleString(
                          undefined,
                          {
                            minimumFractionDigits: 2,
                            maximumFractionDigits: 2,
                          },
                        )}{" "}
                        {pricing.quote?.total.currency}
                      </strong>
                    </div>
                  ),
                )}
              </div>

              <small>
                Source:{" "}
                {pricing.quote.source}
              </small>
            </div>
          )}
        </section>
      </div>

      <section className="dashboard-section">
        <Link
          className="button button--secondary"
          to="/marketplace"
        >
          Browse marketplace
        </Link>
      </section>
    </main>
  );
}