import * as SecureStore from 'expo-secure-store';

import type { SessionTransport } from './types';

const REFRESH_TOKEN_KEY = 'catzilla.refreshToken';

/** Native: the API returns the refresh token in the body and it is kept in the Keychain or Keystore. */
export const sessionTransport: SessionTransport = {npm
  tokenDelivery: 'BODY',
  credentials: 'omit',
  async refreshRequest() {
    const refreshToken = await SecureStore.getItemAsync(REFRESH_TOKEN_KEY);
    return refreshToken ? { refreshToken } : null;
  },
  async keep(tokens) {
    if (tokens.refreshToken) {
      await SecureStore.setItemAsync(REFRESH_TOKEN_KEY, tokens.refreshToken);
    }
  },
  async forget() {
    await SecureStore.deleteItemAsync(REFRESH_TOKEN_KEY);
  },
};
