import { useRef, useState } from 'react';
import { type TextInputInstance, View } from 'react-native';

import {
  type FieldErrors,
  hasErrors,
  PASSWORD_MIN_LENGTH,
  type SignUpInput,
  validateSignUp,
} from '@/domain/auth';
import { Button } from '@/ui/button';
import { FormError } from '@/ui/form-error';
import { TextField } from '@/ui/text-field';

import { authErrorMessage } from './auth-error-message';

type Props = { onSubmit: (input: SignUpInput) => Promise<void> };

export function SignUpForm({ onSubmit }: Props) {
  const [input, setInput] = useState<SignUpInput>({ displayName: '', email: '', password: '' });
  const [errors, setErrors] = useState<FieldErrors<SignUpInput>>({});
  const [formError, setFormError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const emailRef = useRef<TextInputInstance>(null);
  const passwordRef = useRef<TextInputInstance>(null);

  const change = (field: keyof SignUpInput) => (value: string) =>
    setInput((current) => ({ ...current, [field]: value }));

  const submit = async () => {
    if (busy) return;
    const found = validateSignUp(input);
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
        label="Your name"
        value={input.displayName}
        onChangeText={change('displayName')}
        error={errors.displayName}
        autoComplete="name"
        textContentType="name"
        returnKeyType="next"
        onSubmitEditing={() => emailRef.current?.focus()}
        submitBehavior="submit"
      />
      <TextField
        ref={emailRef}
        label="Email"
        value={input.email}
        onChangeText={change('email')}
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
        onChangeText={change('password')}
        error={errors.password}
        hint={`At least ${PASSWORD_MIN_LENGTH} characters.`}
        secureTextEntry
        autoComplete="new-password"
        textContentType="newPassword"
        returnKeyType="go"
        onSubmitEditing={submit}
      />
      <Button label="Create account" onPress={submit} busy={busy} />
    </View>
  );
}
