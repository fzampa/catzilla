import { ApiError } from '@/api/client';

/** A message for a failed sign-in or sign-up that the user can act on. */
export function authErrorMessage(error: unknown): string {
  if (error instanceof ApiError) {
    // 401, 409 and 429 carry a message written for people (see the API's auth exceptions).
    if ((error.status === 401 || error.status === 409 || error.status === 429) && error.detail) {
      return error.detail;
    }
    if (error.status === 400) return 'Check the details and try again.';
    return 'Something went wrong on our side. Try again in a moment.';
  }
  return "Can't reach Catzilla. Check your connection and try again.";
}
