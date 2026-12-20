import { Stack } from 'expo-router';
import { ActivityIndicator, StyleSheet, View } from 'react-native';

import { SessionProvider, useSession } from '@/features/auth/session';
import { colors } from '@/ui/theme';

export default function RootLayout() {
  return (
    <SessionProvider>
      <RootStack />
    </SessionProvider>
  );
}

function RootStack() {
  const session = useSession();

  if (session.status === 'restoring') {
    return (
      <View style={styles.restoring}>
        <ActivityIndicator size="large" color={colors.brand} accessibilityLabel="Loading" />
      </View>
    );
  }

  const signedIn = session.status === 'signedIn';
  return (
    <Stack
      screenOptions={{
        title: 'Catzilla',
        headerTintColor: colors.brand,
        headerTitleStyle: { color: colors.text },
        contentStyle: { backgroundColor: colors.background },
      }}
    >
      <Stack.Protected guard={!signedIn}>
        <Stack.Screen name="index" options={{ headerShown: false }} />
        <Stack.Screen name="sign-in" options={{ title: 'Sign in' }} />
        <Stack.Screen name="sign-up" options={{ title: 'Create account' }} />
      </Stack.Protected>
      <Stack.Protected guard={signedIn}>
        <Stack.Screen name="home" options={{ title: 'Catzilla' }} />
      </Stack.Protected>
    </Stack>
  );
}

const styles = StyleSheet.create({
  restoring: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: colors.background,
  },
});
