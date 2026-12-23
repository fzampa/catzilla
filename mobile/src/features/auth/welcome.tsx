import { StyleSheet, View } from 'react-native';

import { ApiStatusBadge } from '@/features/health/api-status-badge';
import { useApiStatus } from '@/features/health/use-api-status';
import { Brand } from '@/ui/brand';
import { Button } from '@/ui/button';
import { Text } from '@/ui/text';

type Props = { onCreateAccount: () => void; onSignIn: () => void };

/** The first page a signed-out user sees. It mirrors the top of the landing page. */
export function Welcome({ onCreateAccount, onSignIn }: Props) {
  const status = useApiStatus();

  return (
    <View style={styles.container}>
      <Brand />
      <View style={styles.pitch}>
        <Text variant="display" tone="onBrand">
          Look after your cats, together.
        </Text>
        <Text variant="lead" tone="onBrandMuted">
          Health, habits, weight and meals, shared with everyone in your home.
        </Text>
      </View>
      <View style={styles.actions}>
        <Button label="Create account" onPress={onCreateAccount} />
        <Button label="Sign in" variant="secondaryOnBrand" onPress={onSignIn} />
        <View style={styles.status}>
          <ApiStatusBadge status={status} />
        </View>
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  container: { gap: 28 },
  pitch: { gap: 14 },
  actions: { gap: 12 },
  status: { alignItems: 'flex-start' },
});
