// TypeScript implementation placeholder: apps/web/src/api/client.ts
const API_BASE_URL = (
  import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080/api/v1"
).replace(/\/+$/, "");

export interface ApiErrorPayload {
  code?: string;
  message?: string;
  details?: unknown;
  requestId?: string;
}

export class ApiError extends Error {
  readonly status: number;
  readonly code?: string;
  readonly details?: unknown;
  readonly requestId?: string;

  constructor(
    message: string,
    status: number,
    payload?: ApiErrorPayload,
  ) {
    super(message);
    this.name = "ApiError";
    this.status = status;
    this.code = payload?.code;
    this.details = payload?.details;
    this.requestId = payload?.requestId;
  }
}

export interface RequestOptions
  extends Omit<RequestInit, "body" | "headers"> {
  body?: unknown;
  headers?: HeadersInit;
  signal?: AbortSignal;
}

interface ApiEnvelope<T> {
  data?: T;
  result?: T;
  error?: ApiErrorPayload;
}

function getSessionToken(): string | null {
  try {
    return localStorage.getItem("rae_access_token");
  } catch {
    return null;
  }
}

function buildHeaders(
  headers?: HeadersInit,
  body?: unknown,
): Headers {
  const result = new Headers(headers);

  if (body !== undefined && !result.has("Content-Type")) {
    result.set("Content-Type", "application/json");
  }

  result.set("Accept", "application/json");

  const token = getSessionToken();

  if (token && !result.has("Authorization")) {
    result.set("Authorization", `Bearer ${token}`);
  }

  return result;
}

async function parseResponse<T>(
  response: Response,
): Promise<T> {
  const contentType = response.headers.get("content-type") ?? "";
  const isJson = contentType.includes("application/json");

  const payload = isJson
    ? ((await response.json()) as ApiEnvelope<T> | T)
    : await response.text();

  if (!response.ok) {
    const errorPayload =
      typeof payload === "object" &&
      payload !== null &&
      "error" in payload
        ? (payload as ApiEnvelope<T>).error
        : undefined;

    const message =
      errorPayload?.message ??
      (typeof payload === "object" &&
      payload !== null &&
      "message" in payload
        ? String((payload as { message?: unknown }).message)
        : typeof payload === "string" && payload
          ? payload
          : `Request failed with status ${response.status}`);

    throw new ApiError(message, response.status, errorPayload);
  }

  if (!isJson) {
    return payload as T;
  }

  if (
    typeof payload === "object" &&
    payload !== null &&
    ("data" in payload || "result" in payload)
  ) {
    const envelope = payload as ApiEnvelope<T>;
    return (envelope.data ?? envelope.result) as T;
  }

  return payload as T;
}

export async function request<T>(
  path: string,
  options: RequestOptions = {},
): Promise<T> {
  const {
    body,
    headers,
    ...init
  } = options;

  const url = path.startsWith("http")
    ? path
    : `${API_BASE_URL}/${path.replace(/^\/+/, "")}`;

  const response = await fetch(url, {
    ...init,
    headers: buildHeaders(headers, body),
    body:
      body === undefined
        ? undefined
        : typeof body === "string"
          ? body
          : JSON.stringify(body),
  });

  return parseResponse<T>(response);
}

export const apiClient = {
  get<T>(path: string, options?: Omit<RequestOptions, "method" | "body">) {
    return request<T>(path, {
      ...options,
      method: "GET",
    });
  },

  post<T>(
    path: string,
    body?: unknown,
    options?: Omit<RequestOptions, "method" | "body">,
  ) {
    return request<T>(path, {
      ...options,
      method: "POST",
      body,
    });
  },

  put<T>(
    path: string,
    body?: unknown,
    options?: Omit<RequestOptions, "method" | "body">,
  ) {
    return request<T>(path, {
      ...options,
      method: "PUT",
      body,
    });
  },

  patch<T>(
    path: string,
    body?: unknown,
    options?: Omit<RequestOptions, "method" | "body">,
  ) {
    return request<T>(path, {
      ...options,
      method: "PATCH",
      body,
    });
  },

  delete<T>(
    path: string,
    options?: Omit<RequestOptions, "method" | "body">,
  ) {
    return request<T>(path, {
      ...options,
      method: "DELETE",
    });
  },
};

export function setAccessToken(token: string | null): void {
  try {
    if (token) {
      localStorage.setItem("rae_access_token", token);
    } else {
      localStorage.removeItem("rae_access_token");
    }
  } catch {
    // Storage may be unavailable in restricted browser environments.
  }
}