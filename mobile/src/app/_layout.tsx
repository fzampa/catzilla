import { useFonts } from 'expo-font';
import { Stack } from 'expo-router';
import * as SplashScreen from 'expo-splash-screen';
import { StatusBar } from 'expo-status-bar';
import { useEffect } from 'react';
import { ActivityIndicator, StyleSheet, View } from 'react-native';

import { SessionProvider, useSession } from '@/features/auth/session';
import { Brand } from '@/ui/brand';
import '@/ui/global.css';
import { colors, fontFamily } from '@/ui/theme';

SplashScreen.preventAutoHideAsync();

export default function RootLayout() {
  const [fontLoaded, fontError] = useFonts([
    {
      fontFamily,
      fontDefinitions: [
        { path: require('@/assets/fonts/BricolageGrotesque.ttf'), weight: '200 800' },
      ],
    },
  ]);
  // If the font can't be loaded, the app still opens with the system font.
  const ready = fontLoaded || fontError !== null;

  useEffect(() => {
    if (ready) SplashScreen.hideAsync();
  }, [ready]);

  if (!ready) return null;
  return (
    <SessionProvider>
      <StatusBar style="light" />
      <RootStack />
    </SessionProvider>
  );
}

function RootStack() {
  const session = useSession();

  if (session.status === 'restoring') {
    return (
      <View style={styles.restoring}>
        <ActivityIndicator size="large" color={colors.accent} accessibilityLabel="Loading" />
      </View>
    );
  }

  const signedIn = session.status === 'signedIn';
  return (
    <Stack
      screenOptions={{
        title: 'Catzilla',
        headerTitle: () => <Brand size={32} />,
        headerTitleAlign: 'left',
        headerStyle: { backgroundColor: colors.brand },
        headerTintColor: colors.textOnBrand,
        headerShadowVisible: false,
        headerBackButtonDisplayMode: 'minimal',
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
      {/* A reset link, and asking for another one, work whether or not someone is signed in. */}
      <Stack.Screen name="forgot-password" options={{ title: 'Forgot password' }} />
      <Stack.Screen name="reset-password" options={{ title: 'New password' }} />
    </Stack>
  );
}

const styles = StyleSheet.create({
  restoring: {
    flex: 1,
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: colors.brand,
  },
});
