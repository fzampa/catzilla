import { router, useLocalSearchParams } from 'expo-router';

import { resetPassword } from '@/features/auth/auth-api';
import { ResetPassword } from '@/features/auth/reset-password';
import { useSession } from '@/features/auth/session';
import { Screen } from '@/ui/screen';

/** Opened from a password reset link: `/reset-password?token=…`. */
export default function ResetPasswordScreen() {
  const { token } = useLocalSearchParams<{ token?: string }>();
  const { signOut } = useSession();

  const changePassword = async (password: string) => {
    await resetPassword(token ?? '', password);
    // The API has ended every session, so this device's session is over too.
    await signOut();
  };

  return (
    <Screen>
      <ResetPassword
        hasToken={Boolean(token)}
        onSubmit={changePassword}
        onSignIn={() => router.replace('/sign-in')}
        onRequestLink={() => router.replace('/forgot-password')}
      />
    </Screen>
  );
}
