import { useState } from 'react';
import { View } from 'react-native';

import {
  type FieldErrors,
  type ForgotPasswordInput,
  hasErrors,
  validateForgotPassword,
} from '@/domain/auth';
import { Button } from '@/ui/button';
import { FormError } from '@/ui/form-error';
import { TextField } from '@/ui/text-field';

import { authErrorMessage } from './auth-error-message';

type Props = { onSubmit: (input: ForgotPasswordInput) => Promise<void> };

export function ForgotPasswordForm({ onSubmit }: Props) {
  const [email, setEmail] = useState('');
  const [errors, setErrors] = useState<FieldErrors<ForgotPasswordInput>>({});
  const [formError, setFormError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const submit = async () => {
    if (busy) return;
    const found = validateForgotPassword({ email });
    setErrors(found);
    setFormError(null);
    if (hasErrors(found)) return;
    setBusy(true);
    try {
      await onSubmit({ email });
    } catch (error) {
      setFormError(authErrorMessage(error));
      setBusy(false);
    }
  };

  return (
    <View style={{ gap: 16 }}>
      <FormError message={formError} />
      <TextField
        label="Email"
        value={email}
        onChangeText={setEmail}
        error={errors.email}
        autoCapitalize="none"
        autoComplete="email"
        autoCorrect={false}
        inputMode="email"
        textContentType="username"
        returnKeyType="go"
        onSubmitEditing={submit}
      />
      <Button label="Send reset link" onPress={submit} busy={busy} />
    </View>
  );
}
