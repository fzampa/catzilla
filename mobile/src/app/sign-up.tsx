import { Link, router, Stack } from 'expo-router';
import { useState } from 'react';
import { StyleSheet, View } from 'react-native';

import { normalizeEmail, type SignUpInput } from '@/domain/auth';
import { signUp } from '@/features/auth/auth-api';
import { CheckEmail } from '@/features/auth/check-email';
import { SignUpForm } from '@/features/auth/sign-up-form';
import { Card } from '@/ui/card';
import { Screen } from '@/ui/screen';
import { Text } from '@/ui/text';
import { colors } from '@/ui/theme';

export default function SignUpScreen() {
  // Kept in memory rather than in the route, so the address doesn't end up in the browser's URL or history.
  const [sentTo, setSentTo] = useState<string | null>(null);

  const createAccount = async (input: SignUpInput) => {
    await signUp(input);
    setSentTo(normalizeEmail(input.email));
  };

  if (sentTo) {
    return (
      <Screen>
        <Stack.Screen options={{ title: 'Confirm your email' }} />
        <CheckEmail email={sentTo} onSignIn={() => router.replace('/sign-in')} />
      </Screen>
    );
  }

  return (
    <Screen>
      <View style={styles.intro}>
        <Text variant="title">Create your account</Text>
        <Text variant="lead" tone="muted">
          Then set up a home for your cats.
        </Text>
      </View>
      <Card>
        <SignUpForm onSubmit={createAccount} />
      </Card>
      <Text variant="caption" tone="muted" style={styles.switch}>
        Already have an account?{' '}
        <Link href="/sign-in" replace style={styles.link}>
          Sign in
        </Link>
      </Text>
    </Screen>
  );
}

const styles = StyleSheet.create({
  intro: { gap: 6 },
  switch: { textAlign: 'center' },
  link: { color: colors.brand, fontWeight: '700', textDecorationLine: 'underline' },
});
