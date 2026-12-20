import { fireEvent, render, screen } from '@testing-library/react-native';

import { SignUpForm } from './sign-up-form';

describe('SignUpForm', () => {
  it('requires a password of at least 10 characters', async () => {
    const onSubmit = jest.fn();
    await render(<SignUpForm onSubmit={onSubmit} />);

    await fireEvent.changeText(screen.getByLabelText('Your name'), 'Ana');
    await fireEvent.changeText(screen.getByLabelText('Email'), 'ana@example.com');
    await fireEvent.changeText(screen.getByLabelText('Password'), 'short');
    await fireEvent.press(screen.getByRole('button', { name: 'Create account' }));

    expect(screen.getByText('Use at least 10 characters.')).toBeOnTheScreen();
    expect(onSubmit).not.toHaveBeenCalled();
  });

  it('submits a valid account', async () => {
    const onSubmit = jest.fn().mockResolvedValue(undefined);
    await render(<SignUpForm onSubmit={onSubmit} />);

    await fireEvent.changeText(screen.getByLabelText('Your name'), 'Ana');
    await fireEvent.changeText(screen.getByLabelText('Email'), 'ana@example.com');
    await fireEvent.changeText(screen.getByLabelText('Password'), 'long-enough-password');
    await fireEvent.press(screen.getByRole('button', { name: 'Create account' }));

    expect(onSubmit).toHaveBeenCalledWith({
      displayName: 'Ana',
      email: 'ana@example.com',
      password: 'long-enough-password',
    });
  });
});
