import { Link } from 'expo-router';
import { StyleSheet, Text } from 'react-native';

import { useSession } from '@/features/auth/session';
import { SignInForm } from '@/features/auth/sign-in-form';
import { Screen } from '@/ui/screen';
import { colors } from '@/ui/theme';

export default function SignInScreen() {
  const { signIn } = useSession();

  return (
    <Screen>
      <Text style={styles.lead}>Welcome back. Sign in to see your cats.</Text>
      <SignInForm onSubmit={signIn} />
      <Text style={styles.switch}>
        New to Catzilla?{' '}
        <Link href="/sign-up" replace style={styles.link}>
          Create an account
        </Link>
      </Text>
    </Screen>
  );
}

const styles = StyleSheet.create({
  lead: { fontSize: 17, color: colors.textMuted },
  switch: { fontSize: 15, color: colors.textMuted, textAlign: 'center' },
  link: { color: colors.brand, fontWeight: '600' },
});
