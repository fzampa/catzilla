import { hasErrors, normalizeEmail, validateSignIn, validateSignUp } from './auth';

describe('normalizeEmail', () => {
  it('trims and lower-cases', () => {
    expect(normalizeEmail('  Cat@Example.COM ')).toBe('cat@example.com');
  });
});

describe('validateSignIn', () => {
  it('accepts an email and any password', () => {
    expect(validateSignIn({ email: 'cat@example.com', password: 'x' })).toEqual({});
  });

  it('asks for missing fields', () => {
    expect(validateSignIn({ email: ' ', password: '' })).toEqual({
      email: 'Enter your email.',
      password: 'Enter your password.',
    });
  });

  it('rejects an email without a domain', () => {
    expect(validateSignIn({ email: 'cat@home', password: 'x' }).email).toBe('Enter a valid email.');
  });
});

describe('validateSignUp', () => {
  const valid = { displayName: 'Ana', email: 'ana@example.com', password: '0123456789' };

  it('accepts valid input', () => {
    expect(hasErrors(validateSignUp(valid))).toBe(false);
  });

  it('requires a name that is not only spaces', () => {
    expect(validateSignUp({ ...valid, displayName: '   ' }).displayName).toBe('Enter your name.');
  });

  it('requires 10 to 128 password characters, with no other rules', () => {
    expect(validateSignUp({ ...valid, password: '123456789' }).password).toBe(
      'Use at least 10 characters.',
    );
    expect(validateSignUp({ ...valid, password: 'a'.repeat(129) }).password).toBe(
      'Use at most 128 characters.',
    );
    expect(validateSignUp({ ...valid, password: 'aaaaaaaaaa' }).password).toBeUndefined();
  });
});
