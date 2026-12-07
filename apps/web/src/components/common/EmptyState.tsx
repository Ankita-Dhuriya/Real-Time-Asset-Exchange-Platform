// TypeScript implementation placeholder: apps/web/src/components/common/EmptyState.tsx
import type { ReactNode } from "react";

export interface EmptyStateProps {
  title: string;
  description?: string;
  action?: ReactNode;
  icon?: ReactNode;
}

export function EmptyState({
  title,
  description,
  action,
  icon,
}: EmptyStateProps) {
  return (
    <div className="empty-state">
      {icon && (
        <div
          className="empty-state__icon"
          aria-hidden="true"
        >
          {icon}
        </div>
      )}

      <h3>{title}</h3>

      {description && (
        <p>{description}</p>
      )}

      {action && (
        <div className="empty-state__action">
          {action}
        </div>
      )}
    </div>
  );
}