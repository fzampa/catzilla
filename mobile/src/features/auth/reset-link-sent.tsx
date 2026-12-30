import { StyleSheet } from 'react-native';

import { Button } from '@/ui/button';
import { Card } from '@/ui/card';
import { Text } from '@/ui/text';

type Props = { email: string; backLabel: string; onBack: () => void };

/** Shown after asking for a reset link. It doesn't say whether the email has an account. */
export function ResetLinkSent({ email, backLabel, onBack }: Props) {
  return (
    <>
      <Text variant="title">Check your email</Text>
      <Card>
        <Text>
          If <Text style={styles.email}>{email}</Text> has an account, we sent it a link to choose a
          new password.
        </Text>
        <Text variant="caption" tone="muted">
          The link works once, for 1 hour. Asking again replaces it.
        </Text>
        <Button label={backLabel} variant="secondary" onPress={onBack} />
      </Card>
    </>
  );
}

const styles = StyleSheet.create({
  email: { fontWeight: '700' },
});
