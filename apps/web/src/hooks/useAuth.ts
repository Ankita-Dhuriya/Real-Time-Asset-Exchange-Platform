// TypeScript implementation placeholder: apps/web/src/hooks/useAuth.ts
import { useCallback, useEffect, useState } from "react";
import {
  getCurrentUser,
  login,
  logout,
  register,
  type LoginRequest,
  type RegisterRequest,
} from "../api/auth";
import { useAuthStore } from "../stores/authStore";

export function useAuth() {
  const {
    user,
    accessToken,
    isAuthenticated,
    setSession,
    clearSession,
  } = useAuthStore();

  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const signIn = useCallback(
    async (payload: LoginRequest) => {
      setIsLoading(true);
      setError(null);

      try {
        const session = await login(payload);
        setSession(session.user, session.accessToken);
        return session;
      } catch (err) {
        const message =
          err instanceof Error ? err.message : "Unable to sign in.";
        setError(message);
        throw err;
      } finally {
        setIsLoading(false);
      }
    },
    [setSession],
  );

  const signUp = useCallback(
    async (payload: RegisterRequest) => {
      setIsLoading(true);
      setError(null);

      try {
        const session = await register(payload);
        setSession(session.user, session.accessToken);
        return session;
      } catch (err) {
        const message =
          err instanceof Error ? err.message : "Unable to register.";
        setError(message);
        throw err;
      } finally {
        setIsLoading(false);
      }
    },
    [setSession],
  );

  const signOut = useCallback(async () => {
    setIsLoading(true);

    try {
      await logout();
    } finally {
      clearSession();
      setIsLoading(false);
    }
  }, [clearSession]);

  const hydrate = useCallback(async () => {
    if (!accessToken || user) {
      return;
    }

    setIsLoading(true);

    try {
      const currentUser = await getCurrentUser();
      setSession(currentUser, accessToken);
    } catch {
      clearSession();
    } finally {
      setIsLoading(false);
    }
  }, [
    accessToken,
    user,
    setSession,
    clearSession,
  ]);

  useEffect(() => {
    void hydrate();
  }, [hydrate]);

  return {
    user,
    accessToken,
    isAuthenticated,
    isLoading,
    error,
    signIn,
    signUp,
    signOut,
    clearError: () => setError(null),
  };
}