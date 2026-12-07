// TypeScript implementation placeholder: apps/web/src/components/common/ErrorMessage.tsx
import type { ReactNode } from "react";

export interface ErrorMessageProps {
  message: string;
  title?: string;
  action?: ReactNode;
}

export function ErrorMessage({
  message,
  title = "Something went wrong",
  action,
}: ErrorMessageProps) {
  return (
    <div
      className="error-message"
      role="alert"
    >
      <div className="error-message__content">
        <strong>{title}</strong>
        <span>{message}</span>
      </div>

      {action && (
        <div className="error-message__action">
          {action}
        </div>
      )}
    </div>
  );
}