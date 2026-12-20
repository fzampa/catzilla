import { router } from 'expo-router';

import { Welcome } from '@/features/auth/welcome';
import { Screen } from '@/ui/screen';

export default function WelcomeScreen() {
  return (
    <Screen>
      <Welcome
        onCreateAccount={() => router.push('/sign-up')}
        onSignIn={() => router.push('/sign-in')}
      />
    </Screen>
  );
}
