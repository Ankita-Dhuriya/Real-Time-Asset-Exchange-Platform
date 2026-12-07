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

export class SessionExpiredError extends ApiError {
  constructor(
    message = "Your session has expired. Please sign in again.",
    payload?: ApiErrorPayload,
  ) {
    super(message, 401, {
      ...payload,
      code: payload?.code ?? "SESSION_EXPIRED",
    });
    this.name = "SessionExpiredError";
  }
}

export function isSessionExpiredError(
  error: unknown,
): error is SessionExpiredError {
  if (error instanceof SessionExpiredError) {
    return true;
  }
  if (error instanceof ApiError) {
    return (
      error.status === 401 ||
      error.code === "SESSION_EXPIRED" ||
      error.code === "TOKEN_EXPIRED"
    );
  }
  return false;
}

type SessionExpiredListener = (error: SessionExpiredError) => void;

const sessionExpiredListeners = new Set<SessionExpiredListener>();

export function onSessionExpired(
  listener: SessionExpiredListener,
): () => void {
  sessionExpiredListeners.add(listener);
  return () => {
    sessionExpiredListeners.delete(listener);
  };
}

function notifySessionExpired(error: SessionExpiredError): void {
  setAccessToken(null);
  sessionExpiredListeners.forEach((listener) => {
    try {
      listener(error);
    } catch {
      // Ignore listener errors to avoid masking the API error.
    }
  });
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

  let payload: ApiEnvelope<T> | T | string = "";
  try {
    payload = isJson
      ? ((await response.json()) as ApiEnvelope<T> | T)
      : await response.text();
  } catch {
    payload = "";
  }

  if (!response.ok) {
    const errorPayload =
      typeof payload === "object" &&
      payload !== null &&
      "error" in payload
        ? (payload as ApiEnvelope<T>).error
        : undefined;

    const headerRequestId =
      response.headers.get("x-request-id") ?? undefined;

    const mergedPayload: ApiErrorPayload = {
      ...errorPayload,
      requestId: errorPayload?.requestId ?? headerRequestId,
    };

    const message =
      mergedPayload.message ??
      (typeof payload === "object" &&
      payload !== null &&
      "message" in payload &&
      (payload as { message?: unknown }).message
        ? String((payload as { message?: unknown }).message)
        : typeof payload === "string" && payload.trim()
          ? payload.trim()
          : `Request failed with status ${response.status}`);

    if (
      response.status === 401 ||
      mergedPayload.code === "SESSION_EXPIRED" ||
      mergedPayload.code === "TOKEN_EXPIRED"
    ) {
      const sessionError = new SessionExpiredError(message, mergedPayload);
      notifySessionExpired(sessionError);
      throw sessionError;
    }

    throw new ApiError(message, response.status, mergedPayload);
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

  let response: Response;
  try {
    response = await fetch(url, {
      ...init,
      headers: buildHeaders(headers, body),
      body:
        body === undefined
          ? undefined
          : typeof body === "string"
            ? body
            : JSON.stringify(body),
    });
  } catch (err) {
    if (err instanceof DOMException && err.name === "AbortError") {
      throw err;
    }
    throw new ApiError(
      err instanceof Error && err.message
        ? `Network error: ${err.message}`
        : "Network error while contacting the server.",
      0,
      { code: "NETWORK_ERROR" },
    );
  }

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