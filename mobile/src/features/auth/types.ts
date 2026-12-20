/** Shapes of the auth endpoints in contracts/openapi.yaml. */

export type TokenDelivery = 'BODY' | 'COOKIE';

export type TokenResponse = {
  accessToken: string;
  tokenType: string;
  expiresIn: number;
  /** Only present when the refresh token is delivered in the body (native). */
  refreshToken?: string;
  refreshTokenExpiresIn: number;
};

export type RefreshTokenRequest = { refreshToken?: string };

export type User = {
  id: string;
  email: string;
  displayName: string;
  emailVerified: boolean;
  createdAt: string;
};

/**
 * Where the refresh token lives differs per platform (ADR-004, section 7). Each platform's
 * `session-transport` module implements this.
 */
export type SessionTransport = {
  tokenDelivery: TokenDelivery;
  credentials: RequestCredentials;
  /** The body for refresh and logout, or null when there is no session to resume. */
  refreshRequest(): Promise<RefreshTokenRequest | null>;
  keep(tokens: TokenResponse): Promise<void>;
  forget(): Promise<void>;
};
