import { StyleSheet, Text, View } from 'react-native';

import { Button } from '@/ui/button';
import { colors } from '@/ui/theme';

type Props = { email: string; onSignIn: () => void };

/** Shown after sign-up: the account exists, but the email has to be confirmed before signing in. */
export function CheckEmail({ email, onSignIn }: Props) {
  return (
    <View style={styles.container}>
      <Text accessibilityRole="header" style={styles.title}>
        Check your email
      </Text>
      <Text style={styles.body}>
        We sent a confirmation link to <Text style={styles.email}>{email}</Text>. Open it to confirm
        your address, then sign in.
      </Text>
      <Text style={styles.hint}>The link works for 24 hours.</Text>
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
