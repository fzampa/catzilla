import { apiBaseUrl } from '@/config/env';

/** An HTTP error from the API. `detail` is the RFC 9457 problem detail, when the API sent one. */
export class ApiError extends Error {
  constructor(
    readonly status: number,
    message: string,
    readonly detail?: string,
  ) {
    super(message);
    this.name = 'ApiError';
  }
}

export async function getJson<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await request('GET', path, init);
  return (await response.json()) as T;
}

export async function postJson<T>(path: string, body: unknown, init?: RequestInit): Promise<T> {
  const response = await request('POST', path, {
    ...init,
    body: JSON.stringify(body),
    headers: { 'Content-Type': 'application/json', ...init?.headers },
  });
  return (await response.json()) as T;
}

/** A POST whose response body is ignored, such as a 204. */
export async function post(path: string, body: unknown, init?: RequestInit): Promise<void> {
  await request('POST', path, {
    ...init,
    body: JSON.stringify(body),
    headers: { 'Content-Type': 'application/json', ...init?.headers },
  });
}

async function request(method: string, path: string, init?: RequestInit): Promise<Response> {
  const response = await fetch(`${apiBaseUrl}${path}`, {
    ...init,
    method,
    headers: { Accept: 'application/json', ...init?.headers },
  });
  if (!response.ok) {
    const detail = await readProblemDetail(response);
    throw new ApiError(response.status, `${method} ${path} failed with ${response.status}`, detail);
  }
  return response;
}

async function readProblemDetail(response: Response): Promise<string | undefined> {
  try {
    const problem = (await response.json()) as { detail?: unknown };
    return typeof problem.detail === 'string' ? problem.detail : undefined;
  } catch {
    return undefined;
  }
}
