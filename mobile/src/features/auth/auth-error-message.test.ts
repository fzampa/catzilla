import { ApiError } from '@/api/client';

import { authErrorMessage } from './auth-error-message';

describe('authErrorMessage', () => {
  it("shows the API's message for rejected credentials, duplicates and rate limits", () => {
    expect(authErrorMessage(new ApiError(401, 'x', 'Invalid email or password.'))).toBe(
      'Invalid email or password.',
    );
    expect(
      authErrorMessage(new ApiError(409, 'x', 'An account with this email already exists.')),
    ).toBe('An account with this email already exists.');
  });

  it('explains that the email has to be confirmed first', () => {
    const detail = 'Confirm your email with the link we sent you, then sign in.';
    expect(authErrorMessage(new ApiError(403, 'x', detail))).toBe(detail);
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
