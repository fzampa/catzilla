import { Link } from 'expo-router';
import { StyleSheet, Text } from 'react-native';

import { useSession } from '@/features/auth/session';
import { SignUpForm } from '@/features/auth/sign-up-form';
import { Screen } from '@/ui/screen';
import { colors } from '@/ui/theme';

export default function SignUpScreen() {
  const { signUp } = useSession();

  return (
    <Screen>
      <Text style={styles.lead}>Create your account, then set up a home for your cats.</Text>
      <SignUpForm onSubmit={signUp} />
      <Text style={styles.switch}>
        Already have an account?{' '}
        <Link href="/sign-in" replace style={styles.link}>
          Sign in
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
