// TypeScript implementation placeholder: apps/web/src/components/reservations/ReservationForm.tsx
import {
  FormEvent,
  useMemo,
  useState,
} from "react";
import type {
  CreateReservationRequest,
} from "../../types/reservation";
import { Button } from "../common/Button";

export interface ReservationFormProps {
  assetId: string;
  initialValues?: Partial<CreateReservationRequest>;
  loading?: boolean;
  onSubmit: (
    request: CreateReservationRequest,
  ) => Promise<void> | void;
  onCancel?: () => void;
}

interface FormState {
  startTime: string;
  endTime: string;
  quantity: number;
}

function toLocalDateTimeInput(
  value?: string,
): string {
  if (!value) {
    return "";
  }

  const date = new Date(value);

  if (Number.isNaN(date.getTime())) {
    return "";
  }

  const offset = date.getTimezoneOffset();
  const local = new Date(
    date.getTime() - offset * 60_000,
  );

  return local.toISOString().slice(0, 16);
}

export function ReservationForm({
  assetId,
  initialValues,
  loading = false,
  onSubmit,
  onCancel,
}: ReservationFormProps) {
  const initialState = useMemo<FormState>(
    () => ({
      startTime: toLocalDateTimeInput(
        initialValues?.startTime,
      ),
      endTime: toLocalDateTimeInput(
        initialValues?.endTime,
      ),
      quantity: initialValues?.quantity ?? 1,
    }),
    [
      initialValues?.startTime,
      initialValues?.endTime,
      initialValues?.quantity,
    ],
  );

  const [form, setForm] =
    useState<FormState>(initialState);
  const [validationError, setValidationError] =
    useState<string | null>(null);

  const handleSubmit = async (
    event: FormEvent<HTMLFormElement>,
  ) => {
    event.preventDefault();

    const start = new Date(form.startTime);
    const end = new Date(form.endTime);

    if (
      !form.startTime ||
      !form.endTime ||
      Number.isNaN(start.getTime()) ||
      Number.isNaN(end.getTime())
    ) {
      setValidationError(
        "Enter a valid reservation time range.",
      );
      return;
    }

    if (end <= start) {
      setValidationError(
        "End time must be after start time.",
      );
      return;
    }

    if (!Number.isInteger(form.quantity) || form.quantity < 1) {
      setValidationError(
        "Quantity must be at least 1.",
      );
      return;
    }

    setValidationError(null);

    await onSubmit({
      assetId,
      startTime: start.toISOString(),
      endTime: end.toISOString(),
      quantity: form.quantity,
    });
  };

  return (
    <form
      className="reservation-form"
      onSubmit={handleSubmit}
      noValidate
    >
      {validationError && (
        <div
          className="form-error"
          role="alert"
        >
          {validationError}
        </div>
      )}

      <div className="form-field">
        <label htmlFor="reservation-start">
          Start time
        </label>

        <input
          id="reservation-start"
          type="datetime-local"
          value={form.startTime}
          onChange={(event) =>
            setForm((current) => ({
              ...current,
              startTime: event.target.value,
            }))
          }
          required
        />
      </div>

      <div className="form-field">
        <label htmlFor="reservation-end">
          End time
        </label>

        <input
          id="reservation-end"
          type="datetime-local"
          value={form.endTime}
          onChange={(event) =>
            setForm((current) => ({
              ...current,
              endTime: event.target.value,
            }))
          }
          required
        />
      </div>

      <div className="form-field">
        <label htmlFor="reservation-quantity">
          Quantity
        </label>

        <input
          id="reservation-quantity"
          type="number"
          min={1}
          step={1}
          value={form.quantity}
          onChange={(event) =>
            setForm((current) => ({
              ...current,
              quantity: Number(event.target.value),
            }))
          }
          required
        />
      </div>

      <div className="reservation-form__actions">
        {onCancel && (
          <Button
            variant="secondary"
            onClick={onCancel}
            disabled={loading}
          >
            Cancel
          </Button>
        )}

        <Button
          type="submit"
          loading={loading}
        >
          Create reservation
        </Button>
      </div>
    </form>
  );
}