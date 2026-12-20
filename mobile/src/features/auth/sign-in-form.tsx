import { useRef, useState } from 'react';
import { type TextInputInstance, View } from 'react-native';

import { type FieldErrors, hasErrors, type SignInInput, validateSignIn } from '@/domain/auth';
import { Button } from '@/ui/button';
import { FormError } from '@/ui/form-error';
import { TextField } from '@/ui/text-field';

import { authErrorMessage } from './auth-error-message';

type Props = { onSubmit: (input: SignInInput) => Promise<void> };

export function SignInForm({ onSubmit }: Props) {
  const [input, setInput] = useState<SignInInput>({ email: '', password: '' });
  const [errors, setErrors] = useState<FieldErrors<SignInInput>>({});
  const [formError, setFormError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const passwordRef = useRef<TextInputInstance>(null);

  const submit = async () => {
    if (busy) return;
    const found = validateSignIn(input);
    setErrors(found);
    setFormError(null);
    if (hasErrors(found)) return;
    setBusy(true);
    try {
      await onSubmit(input);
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
        value={input.email}
        onChangeText={(email) => setInput((current) => ({ ...current, email }))}
        error={errors.email}
        autoCapitalize="none"
        autoComplete="email"
        autoCorrect={false}
        inputMode="email"
        textContentType="username"
        returnKeyType="next"
        onSubmitEditing={() => passwordRef.current?.focus()}
        submitBehavior="submit"
      />
      <TextField
        ref={passwordRef}
        label="Password"
        value={input.password}
        onChangeText={(password) => setInput((current) => ({ ...current, password }))}
        error={errors.password}
        secureTextEntry
        autoComplete="current-password"
        textContentType="password"
        returnKeyType="go"
        onSubmitEditing={submit}
      />
      <Button label="Sign in" onPress={submit} busy={busy} />
    </View>
  );
}
