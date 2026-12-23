import { router } from 'expo-router';

import { Welcome } from '@/features/auth/welcome';
import { CityScene } from '@/ui/city-scene';
import { Screen } from '@/ui/screen';

export default function WelcomeScreen() {
  return (
    <Screen tone="brand" footer={<CityScene />}>
      <Welcome
        onCreateAccount={() => router.push('/sign-up')}
        onSignIn={() => router.push('/sign-in')}
      />
    </Screen>
  );
}
