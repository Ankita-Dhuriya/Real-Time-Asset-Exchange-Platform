// TypeScript implementation placeholder: apps/web/src/pages/LoginPage.tsx
import {
  FormEvent,
  useEffect,
  useState,
} from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { Button } from "../components/common/Button";
import { ErrorMessage } from "../components/common/ErrorMessage";
import { useAuth } from "../hooks/useAuth";

export function LoginPage() {
  const navigate = useNavigate();
  const location = useLocation();
  const {
    isAuthenticated,
    isLoading,
    error,
    signIn,
    clearError,
  } = useAuth();

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");

  const redirectTo =
    (
      location.state as
        | { from?: { pathname?: string } }
        | undefined
    )?.from?.pathname ?? "/";

  useEffect(() => {
    if (isAuthenticated) {
      navigate(redirectTo, { replace: true });
    }
  }, [isAuthenticated, navigate, redirectTo]);

  const handleSubmit = async (
    event: FormEvent<HTMLFormElement>,
  ) => {
    event.preventDefault();
    clearError();

    try {
      await signIn({
        email: email.trim(),
        password,
      });
    } catch {
      // Authentication error is exposed by useAuth.
    }
  };

  return (
    <main className="auth-page">
      <section
        className="auth-card"
        aria-labelledby="login-title"
      >
        <div className="auth-card__header">
          <span className="page-header__eyebrow">
            Real-Time Asset Exchange
          </span>

          <h1 id="login-title">
            Sign in
          </h1>

          <p>
            Access the asset marketplace,
            reservations, and operational tools.
          </p>
        </div>

        {error && (
          <ErrorMessage
            message={error}
            title="Sign-in failed"
          />
        )}

        <form
          className="auth-form"
          onSubmit={handleSubmit}
          noValidate
        >
          <div className="form-field">
            <label htmlFor="login-email">
              Email address
            </label>

            <input
              id="login-email"
              name="email"
              type="email"
              autoComplete="email"
              value={email}
              onChange={(event) => {
                setEmail(event.target.value);
                clearError();
              }}
              required
              disabled={isLoading}
            />
          </div>

          <div className="form-field">
            <label htmlFor="login-password">
              Password
            </label>

            <input
              id="login-password"
              name="password"
              type="password"
              autoComplete="current-password"
              value={password}
              onChange={(event) => {
                setPassword(event.target.value);
                clearError();
              }}
              required
              minLength={8}
              disabled={isLoading}
            />
          </div>

          <Button
            type="submit"
            fullWidth
            loading={isLoading}
            disabled={!email.trim() || !password}
          >
            Sign in
          </Button>
        </form>
      </section>
    </main>
  );
}