import {
  createContext,
  type ReactNode,
  use,
  useCallback,
  useEffect,
  useMemo,
  useState,
} from 'react';

import type { SignInInput, SignUpInput } from '@/domain/auth';

import * as authApi from './auth-api';
import { sessionTransport as transport } from './session-transport';
import type { TokenResponse, User } from './types';

export type SessionState =
  { status: 'restoring' } | { status: 'signedOut' } | { status: 'signedIn'; user: User };

type Session = SessionState & {
  signIn(input: SignInInput): Promise<void>;
  signUp(input: SignUpInput): Promise<void>;
  signOut(): Promise<void>;
};

const SessionContext = createContext<Session | null>(null);

export function useSession(): Session {
  const session = use(SessionContext);
  if (!session) throw new Error('useSession must be used inside <SessionProvider>');
  return session;
}

/**
 * Holds the signed-in user. On start the session is resumed from the refresh token, if there is one.
 * The access token is only used to load the user for now; when other endpoints need it, keep it in
 * memory here, never in storage (ADR-004, section 7).
 */
export function SessionProvider({ children }: { children: ReactNode }) {
  const [state, setState] = useState<SessionState>({ status: 'restoring' });

  const start = useCallback(async (tokens: TokenResponse) => {
    await transport.keep(tokens);
    const user = await authApi.fetchMe(tokens.accessToken);
    setState({ status: 'signedIn', user });
  }, []);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        const body = await transport.refreshRequest();
        if (!body) throw new Error('No session to resume');
        const tokens = await authApi.refresh(body);
        if (!cancelled) await start(tokens);
      } catch {
        await transport.forget().catch(() => undefined);
        if (!cancelled) setState({ status: 'signedOut' });
      }
    })();
    return () => {
      cancelled = true;
    };
  }, [start]);

  const signIn = useCallback(
    async (input: SignInInput) => start(await authApi.signIn(input)),
    [start],
  );
  const signUp = useCallback(
    async (input: SignUpInput) => start(await authApi.signUp(input)),
    [start],
  );
  const signOut = useCallback(async () => {
    try {
      const body = await transport.refreshRequest();
      if (body) await authApi.signOut(body);
    } catch {
      // Signing out locally still works when the API can't be reached.
    } finally {
      await transport.forget().catch(() => undefined);
      setState({ status: 'signedOut' });
    }
  }, []);

  const session = useMemo(
    () => ({ ...state, signIn, signUp, signOut }),
    [state, signIn, signUp, signOut],
  );
  return <SessionContext value={session}>{children}</SessionContext>;
}
