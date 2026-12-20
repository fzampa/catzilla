import { Image } from 'expo-image';
import { StyleSheet, Text, View } from 'react-native';

import { ApiStatusBadge } from '@/features/health/api-status-badge';
import { useApiStatus } from '@/features/health/use-api-status';
import { Button } from '@/ui/button';
import { colors } from '@/ui/theme';

type Props = { onCreateAccount: () => void; onSignIn: () => void };

/** The first page a signed-out user sees. */
export function Welcome({ onCreateAccount, onSignIn }: Props) {
  const status = useApiStatus();

  return (
    <View style={styles.container}>
      <View style={styles.hero}>
        <Image
          source={require('@/assets/images/icon.png')}
          style={styles.logo}
          accessibilityIgnoresInvertColors
          alt=""
        />
        <Text accessibilityRole="header" style={styles.title}>
          Catzilla
        </Text>
        <Text style={styles.tagline}>
          Look after your cats together: health, habits, weight and meals, shared with everyone in
          your home.
        </Text>
      </View>
      <View style={styles.actions}>
        <Button label="Create account" onPress={onCreateAccount} />
        <Button label="Sign in" variant="secondary" onPress={onSignIn} />
        <View style={styles.status}>
          <ApiStatusBadge status={status} />
        </View>
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, justifyContent: 'space-between', gap: 32 },
  hero: { flex: 1, alignItems: 'center', justifyContent: 'center', gap: 12 },
  logo: { width: 112, height: 112, borderRadius: 24 },
  title: { fontSize: 36, fontWeight: '800', color: colors.text },
  tagline: { fontSize: 17, lineHeight: 24, textAlign: 'center', color: colors.textMuted },
  actions: { gap: 12 },
  status: { alignItems: 'center', marginTop: 8 },
});
