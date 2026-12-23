import { StyleSheet } from 'react-native';

import { Button } from '@/ui/button';
import { Card } from '@/ui/card';
import { Text } from '@/ui/text';

type Props = { email: string; onSignIn: () => void };

/** Shown after sign-up: the account exists, but the email has to be confirmed before signing in. */
export function CheckEmail({ email, onSignIn }: Props) {
  return (
    <>
      <Text variant="title">Check your email</Text>
      <Card>
        <Text>
          We sent a confirmation link to <Text style={styles.email}>{email}</Text>. Open it to
          confirm your address, then sign in.
        </Text>
        <Text variant="caption" tone="muted">
          The link works for 24 hours.
        </Text>
        <Button label="Go to sign in" onPress={onSignIn} />
      </Card>
    </>
  );
}

const styles = StyleSheet.create({
  email: { fontWeight: '700' },
});
