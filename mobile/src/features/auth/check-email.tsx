import { StyleSheet, Text, View } from 'react-native';

import { Button } from '@/ui/button';
import { colors } from '@/ui/theme';

type Props = { email: string; onSignIn: () => void };

/**
 * Shown after sign-up. The API answers the same when the email already had an account, so the text covers both cases
 * without saying which one applies.
 */
export function CheckEmail({ email, onSignIn }: Props) {
  return (
    <View style={styles.container}>
      <Text accessibilityRole="header" style={styles.title}>
        Check your email
      </Text>
      <Text style={styles.body}>
        If <Text style={styles.email}>{email}</Text> is new to Catzilla, we sent it a confirmation
        link. Open it to confirm your address, then sign in.
      </Text>
      <Text style={styles.hint}>
        The link works for 24 hours. If you already have an account, sign in with your password.
      </Text>
      <Button label="Go to sign in" onPress={onSignIn} />
    </View>
  );
}

const styles = StyleSheet.create({
  container: { gap: 16 },
  title: { fontSize: 28, fontWeight: '700', color: colors.text },
  body: { fontSize: 17, lineHeight: 24, color: colors.text },
  email: { fontWeight: '700' },
  hint: { fontSize: 15, color: colors.textMuted },
});
