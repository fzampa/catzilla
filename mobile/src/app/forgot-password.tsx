import { router } from 'expo-router';
import { useState } from 'react';
import { StyleSheet, View } from 'react-native';

import { type ForgotPasswordInput, normalizeEmail } from '@/domain/auth';
import { forgotPassword } from '@/features/auth/auth-api';
import { ForgotPasswordForm } from '@/features/auth/forgot-password-form';
import { ResetLinkSent } from '@/features/auth/reset-link-sent';
import { useSession } from '@/features/auth/session';
import { Card } from '@/ui/card';
import { Screen } from '@/ui/screen';
import { Text } from '@/ui/text';

export default function ForgotPasswordScreen() {
  const signedIn = useSession().status === 'signedIn';
  // Kept in memory rather than in the route, so the address doesn't end up in the browser's URL or history.
  const [sentTo, setSentTo] = useState<string | null>(null);

  const requestLink = async (input: ForgotPasswordInput) => {
    await forgotPassword(input);
    setSentTo(normalizeEmail(input.email));
  };

  if (sentTo) {
    return (
      <Screen>
        <ResetLinkSent
          email={sentTo}
          backLabel={signedIn ? 'Back to Catzilla' : 'Back to sign in'}
          // The sign-in page isn't available while signed in.
          onBack={() => (signedIn ? router.replace('/home') : router.dismissTo('/sign-in'))}
        />
      </Screen>
    );
  }

  return (
    <Screen>
      <View style={styles.intro}>
        <Text variant="title">Forgot your password?</Text>
        <Text variant="lead" tone="muted">
          Enter your email and we&apos;ll send you a link to choose a new one.
        </Text>
      </View>
      <Card>
        <ForgotPasswordForm onSubmit={requestLink} />
      </Card>
    </Screen>
  );
}

const styles = StyleSheet.create({
  intro: { gap: 6 },
});
