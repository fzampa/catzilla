import { fireEvent, render, screen } from '@testing-library/react-native';

import { ApiError } from '@/api/client';

import { SignInForm } from './sign-in-form';

describe('SignInForm', () => {
  it('shows field errors and does not submit invalid input', async () => {
    const onSubmit = jest.fn();
    await render(<SignInForm onSubmit={onSubmit} />);

    await fireEvent.press(screen.getByRole('button', { name: 'Sign in' }));

    expect(screen.getByText('Enter your email.')).toBeOnTheScreen();
    expect(screen.getByText('Enter your password.')).toBeOnTheScreen();
    expect(onSubmit).not.toHaveBeenCalled();
  });

  it('submits the entered credentials', async () => {
    const onSubmit = jest.fn().mockResolvedValue(undefined);
    await render(<SignInForm onSubmit={onSubmit} />);

    await fireEvent.changeText(screen.getByLabelText('Email'), 'ana@example.com');
    await fireEvent.changeText(screen.getByLabelText('Password'), 'secret-password');
    await fireEvent.press(screen.getByRole('button', { name: 'Sign in' }));

    expect(onSubmit).toHaveBeenCalledWith({
      email: 'ana@example.com',
      password: 'secret-password',
    });
  });

  it('shows why the API rejected the sign-in', async () => {
    const onSubmit = jest
      .fn()
      .mockRejectedValue(new ApiError(401, 'x', 'Invalid email or password.'));
    await render(<SignInForm onSubmit={onSubmit} />);

    await fireEvent.changeText(screen.getByLabelText('Email'), 'ana@example.com');
    await fireEvent.changeText(screen.getByLabelText('Password'), 'wrong');
    await fireEvent.press(screen.getByRole('button', { name: 'Sign in' }));

    expect(await screen.findByRole('alert')).toHaveTextContent('Invalid email or password.');
  });
});
