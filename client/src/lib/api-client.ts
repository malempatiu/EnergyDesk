import { ApiError, type ApiErrorBody } from './api-error';

function resolveApiBaseUrl(): string {
  const configured = import.meta.env.VITE_API_BASE_URL?.trim();
  if (configured !== undefined && configured !== '') {
    return configured.replace(/\/+$/, '').replace(/\/api\/v1$/, '');
  }

  // In local Vite development without an explicit origin, use a relative path
  // so requests flow through the dev server /api proxy without CORS failures.
  if (import.meta.env.MODE === 'development') {
    return '';
  }

  return 'http://localhost:8080';
}

export const API_BASE_URL = resolveApiBaseUrl();

export type QueryParams = Record<string, string | number | boolean | null | undefined>;

export interface ApiRequestOptions extends Omit<RequestInit, 'body'> {
  params?: QueryParams;
  body?: unknown;
}

function buildUrl(path: string, params?: QueryParams): string {
  const normalizedPath = path.startsWith('/') ? path : `/${path}`;
  const base = `${API_BASE_URL}${normalizedPath}`;

  if (!params) {
    return base;
  }

  const searchParams = new URLSearchParams();
  for (const [key, value] of Object.entries(params)) {
    if (value !== undefined && value !== null && value !== '') {
      searchParams.set(key, String(value));
    }
  }

  const queryString = searchParams.toString();
  return queryString ? `${base}?${queryString}` : base;
}

function isErrorBody(value: unknown): value is ApiErrorBody {
  return typeof value === 'object' && value !== null;
}

function fallbackMessageForStatus(status: number): string {
  switch (status) {
    case 400:
      return 'The request contains invalid data. Please review your input and try again.';
    case 404:
      return 'The requested resource could not be found.';
    case 409:
      return 'The request conflicts with existing data.';
    default:
      if (status >= 500) {
        return 'The server encountered an error while processing your request. Please try again.';
      }
      return `Request failed with status ${status}.`;
  }
}

async function parseJsonSafely(response: Response): Promise<unknown> {
  const text = await response.text();
  if (!text.trim()) {
    return undefined;
  }

  try {
    return JSON.parse(text) as unknown;
  } catch {
    return undefined;
  }
}

export async function apiRequest<T>(path: string, options: ApiRequestOptions = {}): Promise<T> {
  const { params, body, headers: customHeaders, ...rest } = options;
  const headers = new Headers(customHeaders);

  if (!headers.has('Accept')) {
    headers.set('Accept', 'application/json');
  }

  let serializedBody: BodyInit | undefined;
  if (body !== undefined) {
    if (!headers.has('Content-Type')) {
      headers.set('Content-Type', 'application/json');
    }
    serializedBody = JSON.stringify(body);
  }

  let response: Response;
  try {
    response = await fetch(buildUrl(path, params), {
      ...rest,
      headers,
      body: serializedBody,
    });
  } catch (error) {
    if (error instanceof DOMException && error.name === 'AbortError') {
      throw error;
    }
    throw new ApiError(
      'Unable to reach the EnergyDesk API. Check that the server is running and try again.',
      0,
      error,
    );
  }

  const parsedBody = await parseJsonSafely(response);

  if (!response.ok) {
    const serverMessage =
      isErrorBody(parsedBody) && typeof parsedBody.message === 'string'
        ? parsedBody.message.trim()
        : '';

    throw new ApiError(
      serverMessage || fallbackMessageForStatus(response.status),
      response.status,
      parsedBody,
    );
  }

  return parsedBody as T;
}
