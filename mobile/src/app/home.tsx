import { StyleSheet, Text } from 'react-native';

import { useSession } from '@/features/auth/session';
import { Button } from '@/ui/button';
import { Screen } from '@/ui/screen';
import { colors } from '@/ui/theme';

/** A placeholder for the signed-in start page, until Homes and cats exist. */
export default function HomeScreen() {
  const session = useSession();
  const name = session.status === 'signedIn' ? session.user.displayName : '';

  return (
    <Screen>
      <Text accessibilityRole="header" style={styles.title}>
        Hi, {name}
      </Text>
      <Text style={styles.body}>You&apos;re signed in. Your homes and cats will appear here.</Text>
      <Button label="Sign out" variant="secondary" onPress={session.signOut} />
    </Screen>
  );
}

const styles = StyleSheet.create({
  title: { fontSize: 28, fontWeight: '700', color: colors.text },
  body: { fontSize: 17, lineHeight: 24, color: colors.textMuted },
});
