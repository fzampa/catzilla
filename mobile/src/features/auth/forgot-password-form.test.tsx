import { fireEvent, render, screen } from '@testing-library/react-native';

import { ApiError } from '@/api/client';

import { ForgotPasswordForm } from './forgot-password-form';

describe('ForgotPasswordForm', () => {
  it('does not submit an invalid email', async () => {
    const onSubmit = jest.fn();
    await render(<ForgotPasswordForm onSubmit={onSubmit} />);

    await fireEvent.press(screen.getByRole('button', { name: 'Send reset link' }));

    expect(screen.getByText('Enter your email.')).toBeOnTheScreen();
    expect(onSubmit).not.toHaveBeenCalled();
  });

  it('submits the email and shows when there were too many requests', async () => {
    const detail = 'Too many password reset requests. Try again later.';
    const onSubmit = jest.fn().mockRejectedValue(new ApiError(429, 'x', detail));
    await render(<ForgotPasswordForm onSubmit={onSubmit} />);

    await fireEvent.changeText(screen.getByLabelText('Email'), 'ana@example.com');
    await fireEvent.press(screen.getByRole('button', { name: 'Send reset link' }));

    expect(onSubmit).toHaveBeenCalledWith({ email: 'ana@example.com' });
    expect(await screen.findByRole('alert')).toHaveTextContent(detail);
  });
});
