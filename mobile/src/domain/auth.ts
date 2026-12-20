/** Sign-up and sign-in rules, matching the API's (ADR-004, section 1). */

export const PASSWORD_MIN_LENGTH = 10;
export const PASSWORD_MAX_LENGTH = 128;
export const DISPLAY_NAME_MAX_LENGTH = 100;
export const EMAIL_MAX_LENGTH = 320;

export type SignInInput = { email: string; password: string };
export type SignUpInput = SignInInput & { displayName: string };

export type FieldErrors<T> = Partial<Record<keyof T, string>>;

/** Emails are compared trimmed and lower-cased, as the API stores them. */
export function normalizeEmail(email: string): string {
  return email.trim().toLowerCase();
}

// Deliberately loose: the API has the final say, this only catches typos early.
const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

function emailError(email: string): string | undefined {
  const normalized = normalizeEmail(email);
  if (!normalized) return 'Enter your email.';
  if (normalized.length > EMAIL_MAX_LENGTH || !emailPattern.test(normalized)) {
    return 'Enter a valid email.';
  }
  return undefined;
}

export function validateSignIn(input: SignInInput): FieldErrors<SignInInput> {
  const errors: FieldErrors<SignInInput> = {};
  const email = emailError(input.email);
  if (email) errors.email = email;
  if (!input.password) errors.password = 'Enter your password.';
  return errors;
}

export function validateSignUp(input: SignUpInput): FieldErrors<SignUpInput> {
  const errors: FieldErrors<SignUpInput> = {};
  const displayName = input.displayName.trim();
  if (!displayName) errors.displayName = 'Enter your name.';
  else if (displayName.length > DISPLAY_NAME_MAX_LENGTH) {
    errors.displayName = `Use at most ${DISPLAY_NAME_MAX_LENGTH} characters.`;
  }
  const email = emailError(input.email);
  if (email) errors.email = email;
  if (input.password.length < PASSWORD_MIN_LENGTH) {
    errors.password = `Use at least ${PASSWORD_MIN_LENGTH} characters.`;
  } else if (input.password.length > PASSWORD_MAX_LENGTH) {
    errors.password = `Use at most ${PASSWORD_MAX_LENGTH} characters.`;
  }
  return errors;
}

export function hasErrors<T>(errors: FieldErrors<T>): boolean {
  return Object.keys(errors).length > 0;
}
