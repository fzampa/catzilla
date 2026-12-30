import { useState } from 'react';
import { StyleSheet, View } from 'react-native';

import { ApiError } from '@/api/client';
import {
  type FieldErrors,
  hasErrors,
  type NewPasswordInput,
  PASSWORD_MIN_LENGTH,
  validateNewPassword,
} from '@/domain/auth';
import { Button } from '@/ui/button';
import { Card } from '@/ui/card';
import { FormError } from '@/ui/form-error';
import { Text } from '@/ui/text';
import { TextField } from '@/ui/text-field';

import { authErrorMessage } from './auth-error-message';

type Props = {
  /** False when the page was opened without a token, for example from a link that was cut off. */
  hasToken: boolean;
  onSubmit: (password: string) => Promise<void>;
  onSignIn: () => void;
  onRequestLink: () => void;
};

/** Choose a new password after opening a reset link, or ask for another link if this one doesn't work. */
export function ResetPassword({ hasToken, onSubmit, onSignIn, onRequestLink }: Props) {
  const [step, setStep] = useState<'form' | 'done' | 'badLink'>(hasToken ? 'form' : 'badLink');
  const [password, setPassword] = useState('');
  const [errors, setErrors] = useState<FieldErrors<NewPasswordInput>>({});
  const [formError, setFormError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const submit = async () => {
    if (busy) return;
    const found = validateNewPassword({ password });
    setErrors(found);
    setFormError(null);
    if (hasErrors(found)) return;
    setBusy(true);
    try {
      await onSubmit(password);
      setStep('done');
    } catch (error) {
      // The password already passed the API's rules above, so a 400 is about the link.
      if (error instanceof ApiError && error.status === 400) setStep('badLink');
      else setFormError(authErrorMessage(error));
      setBusy(false);
    }
  };

  if (step === 'badLink') {
    return (
      <>
        <Text variant="title">This link doesn&apos;t work</Text>
        <Card>
          <Text>It may have expired, been used already, or been replaced by a newer one.</Text>
          <Button label="Get a new link" onPress={onRequestLink} />
        </Card>
      </>
    );
  }

  if (step === 'done') {
    return (
      <>
        <Text variant="title">Password changed</Text>
        <Card>
          <Text>You&apos;re signed out on all your devices. Sign in with your new password.</Text>
          <Button label="Go to sign in" onPress={onSignIn} />
        </Card>
      </>
    );
  }

  return (
    <>
      <View style={styles.intro}>
        <Text variant="title">Choose a new password</Text>
        <Text variant="lead" tone="muted">
          This signs you out on all your devices.
        </Text>
      </View>
      <Card>
        <FormError message={formError} />
        <TextField
          label="New password"
          value={password}
          onChangeText={setPassword}
          error={errors.password}
          hint={`At least ${PASSWORD_MIN_LENGTH} characters.`}
          secureTextEntry
          autoComplete="new-password"
          textContentType="newPassword"
          returnKeyType="go"
          onSubmitEditing={submit}
        />
        <Button label="Change password" onPress={submit} busy={busy} />
      </Card>
    </>
  );
}

const styles = StyleSheet.create({
  intro: { gap: 6 },
});
