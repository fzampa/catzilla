import { Link } from 'expo-router';
import { StyleSheet, View } from 'react-native';

import { useSession } from '@/features/auth/session';
import { SignInForm } from '@/features/auth/sign-in-form';
import { Card } from '@/ui/card';
import { Screen } from '@/ui/screen';
import { Text } from '@/ui/text';
import { colors } from '@/ui/theme';

export default function SignInScreen() {
  const { signIn } = useSession();

  return (
    <Screen>
      <View style={styles.intro}>
        <Text variant="title">Welcome back</Text>
        <Text variant="lead" tone="muted">
          Sign in to see your cats.
        </Text>
      </View>
      <Card>
        <SignInForm onSubmit={signIn} />
        <Text variant="caption" style={styles.switch}>
          <Link href="/forgot-password" style={styles.link}>
            Forgot your password?
          </Link>
        </Text>
      </Card>
      <Text variant="caption" tone="muted" style={styles.switch}>
        New to Catzilla?{' '}
        <Link href="/sign-up" replace style={styles.link}>
          Create an account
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
