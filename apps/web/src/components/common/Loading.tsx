// TypeScript implementation placeholder: apps/web/src/components/common/Loading.tsx
export interface LoadingProps {
  label?: string;
  fullPage?: boolean;
}

export function Loading({
  label = "Loading…",
  fullPage = false,
}: LoadingProps) {
  return (
    <div
      className={
        fullPage
          ? "loading loading--full-page"
          : "loading"
      }
      role="status"
      aria-live="polite"
      aria-label={label}
    >
      <span
        className="loading__spinner"
        aria-hidden="true"
      />
      <span>{label}</span>
    </div>
  );
}