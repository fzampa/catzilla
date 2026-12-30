import { ApiError } from '@/api/client';

const peopleReadableStatuses = new Set([401, 403, 409, 429]);

/** A message for a failed sign-in, sign-up or password reset that the user can act on. */
export function authErrorMessage(error: unknown): string {
  if (error instanceof ApiError) {
    // These carry a message written for people (see the API's auth exceptions), such as
    // 403 when the email isn't verified yet.
    if (peopleReadableStatuses.has(error.status) && error.detail) {
      return error.detail;
    }
    if (error.status === 400) return 'Check the details and try again.';
    return 'Something went wrong on our side. Try again in a moment.';
  }
  return "Can't reach Catzilla. Check your connection and try again.";
}
