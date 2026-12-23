import { useSession } from '@/features/auth/session';
import { Button } from '@/ui/button';
import { Card } from '@/ui/card';
import { Screen } from '@/ui/screen';
import { Text } from '@/ui/text';

/** A placeholder for the signed-in start page, until Homes and cats exist. */
export default function HomeScreen() {
  const session = useSession();
  const name = session.status === 'signedIn' ? session.user.displayName : '';

  return (
    <Screen>
      <Text variant="title">Hi, {name}</Text>
      <Card>
        <Text tone="muted">You&apos;re signed in. Your homes and cats will appear here.</Text>
      </Card>
      <Button label="Sign out" variant="secondary" onPress={session.signOut} />
    </Screen>
  );
}
