import type { SessionTransport } from './types';

/**
 * Web: the API keeps the refresh token in an HttpOnly cookie that JavaScript can't read, so there is
 * nothing to store. `include` sends the cookie to the API in development, where it runs on another port.
 */
export const sessionTransport: SessionTransport = {
  tokenDelivery: 'COOKIE',
  credentials: 'include',
  async refreshRequest() {
    // The cookie may or may not be there; only the API can tell.
    return {};
  },
  async keep() {},
  async forget() {},
};
