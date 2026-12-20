import { getJson, post, postJson } from '@/api/client';
import { normalizeEmail, type SignInInput, type SignUpInput } from '@/domain/auth';

import { sessionTransport as transport } from './session-transport';
import type { RefreshTokenRequest, TokenResponse, User } from './types';

const init = (): RequestInit => ({ credentials: transport.credentials });

export function signIn({ email, password }: SignInInput): Promise<TokenResponse> {
  return postJson<TokenResponse>(
    '/api/v1/auth/login',
    { email: normalizeEmail(email), password, tokenDelivery: transport.tokenDelivery },
    init(),
  );
}

/** Creates the account and has a verification link sent. It doesn't sign in: that needs a verified email. */
export function signUp({ email, password, displayName }: SignUpInput): Promise<void> {
  return post('/api/v1/auth/register', {
    email: normalizeEmail(email),
    password,
    displayName: displayName.trim(),
  });
}

export function refresh(body: RefreshTokenRequest): Promise<TokenResponse> {
  return postJson<TokenResponse>('/api/v1/auth/refresh', body, init());
}

export function signOut(body: RefreshTokenRequest): Promise<void> {
  return post('/api/v1/auth/logout', body, init());
}

export function fetchMe(accessToken: string): Promise<User> {
  return getJson<User>('/api/v1/me', { headers: { Authorization: `Bearer ${accessToken}` } });
}
