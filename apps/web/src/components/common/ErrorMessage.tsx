import type { ReactNode } from "react";

export interface ErrorMessageProps {
  message: string;
  title?: string;
  code?: string;
  requestId?: string;
  variant?: "error" | "session-expired";
  onDismiss?: () => void;
  action?: ReactNode;
}

export function ErrorMessage({
  message,
  title,
  code,
  requestId,
  variant = "error",
  onDismiss,
  action,
}: ErrorMessageProps) {
  const resolvedTitle =
    title ??
    (variant === "session-expired"
      ? "Session expired"
      : "Something went wrong");

  return (
    <div
      className={`error-message error-message--${variant}`}
      role="alert"
      aria-live="assertive"
    >
      <div className="error-message__content">
        <strong>{resolvedTitle}</strong>
        <span>{message}</span>
        {(code || requestId) && (
          <small className="error-message__meta">
            {code ? `Code: ${code}` : ""}
            {code && requestId ? " · " : ""}
            {requestId ? `Ref: ${requestId}` : ""}
          </small>
        )}
      </div>

      {(action || onDismiss) && (
        <div className="error-message__action">
          {action}
          {onDismiss && (
            <button
              type="button"
              className="error-message__dismiss"
              onClick={onDismiss}
              aria-label="Dismiss error"
            >
              Dismiss
            </button>
          )}
        </div>
      )}
    </div>
  );
}