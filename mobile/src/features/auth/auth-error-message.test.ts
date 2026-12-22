import { ApiError } from '@/api/client';

import { authErrorMessage } from './auth-error-message';

describe('authErrorMessage', () => {
  it("shows the API's message for a rejected sign-in and rate limits", () => {
    const rejected = 'Invalid email or password. If you just signed up, confirm your email first.';
    expect(authErrorMessage(new ApiError(401, 'x', rejected))).toBe(rejected);
    const limited = 'Too many attempts. Try again later.';
    expect(authErrorMessage(new ApiError(429, 'x', limited))).toBe(limited);
  });

  it('hides server details', () => {
    expect(authErrorMessage(new ApiError(500, 'x', 'NullPointerException'))).toBe(
      'Something went wrong on our side. Try again in a moment.',
    );
  });

  it('explains a network failure', () => {
    expect(authErrorMessage(new TypeError('Failed to fetch'))).toMatch(/Can't reach Catzilla/);
  });
});
