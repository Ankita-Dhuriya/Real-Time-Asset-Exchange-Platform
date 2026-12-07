// TypeScript implementation placeholder: apps/web/src/api/auth.ts
import { apiClient, setAccessToken } from "./client";

export interface AuthUser {
  id: string;
  email: string;
  name: string;
  role: "CUSTOMER" | "PROVIDER" | "OPERATOR" | "ADMIN";
}

export interface AuthSession {
  accessToken: string;
  refreshToken?: string;
  expiresAt?: string;
  user: AuthUser;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  email: string;
  password: string;
  name: string;
  role?: AuthUser["role"];
}

export async function login(
  payload: LoginRequest,
): Promise<AuthSession> {
  const session = await apiClient.post<AuthSession>(
    "/auth/login",
    payload,
  );

  setAccessToken(session.accessToken);
  return session;
}

export async function register(
  payload: RegisterRequest,
): Promise<AuthSession> {
  const session = await apiClient.post<AuthSession>(
    "/auth/register",
    payload,
  );

  setAccessToken(session.accessToken);
  return session;
}

export async function getCurrentUser(): Promise<AuthUser> {
  return apiClient.get<AuthUser>("/auth/me");
}

export async function refreshSession(
  refreshToken: string,
): Promise<AuthSession> {
  const session = await apiClient.post<AuthSession>(
    "/auth/refresh",
    { refreshToken },
  );

  setAccessToken(session.accessToken);
  return session;
}

export async function logout(): Promise<void> {
  try {
    await apiClient.post<void>("/auth/logout");
  } finally {
    setAccessToken(null);
  }
}