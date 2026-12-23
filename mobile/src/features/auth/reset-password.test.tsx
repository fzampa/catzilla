import { fireEvent, render, screen } from '@testing-library/react-native';

import { ApiError } from '@/api/client';

import { ResetPassword } from './reset-password';

const callbacks = () => ({ onSubmit: jest.fn(), onSignIn: jest.fn(), onRequestLink: jest.fn() });

async function submit(password: string) {
  await fireEvent.changeText(screen.getByLabelText('New password'), password);
  await fireEvent.press(screen.getByRole('button', { name: 'Change password' }));
}

describe('ResetPassword', () => {
  it('requires a password of at least 10 characters', async () => {
    const props = callbacks();
    await render(<ResetPassword hasToken {...props} />);

    await submit('short');

    expect(screen.getByText('Use at least 10 characters.')).toBeOnTheScreen();
    expect(props.onSubmit).not.toHaveBeenCalled();
  });

  it('changes the password and leads to sign-in', async () => {
    const props = callbacks();
    props.onSubmit.mockResolvedValue(undefined);
    await render(<ResetPassword hasToken {...props} />);

    await submit('long-enough-password');

    expect(props.onSubmit).toHaveBeenCalledWith('long-enough-password');
    expect(await screen.findByText('Password changed')).toBeOnTheScreen();
    await fireEvent.press(screen.getByRole('button', { name: 'Go to sign in' }));
    expect(props.onSignIn).toHaveBeenCalled();
  });

  it('offers a new link when the API rejects this one', async () => {
    const props = callbacks();
    props.onSubmit.mockRejectedValue(new ApiError(400, 'x', 'Invalid link'));
    await render(<ResetPassword hasToken {...props} />);

    await submit('long-enough-password');

    await fireEvent.press(await screen.findByRole('button', { name: 'Get a new link' }));
    expect(props.onRequestLink).toHaveBeenCalled();
  });

  it('offers a new link when the link has no token', async () => {
    await render(<ResetPassword hasToken={false} {...callbacks()} />);

    expect(screen.getByText("This link doesn't work")).toBeOnTheScreen();
  });

  it('keeps the form when the API is unreachable, so it can be tried again', async () => {
    const props = callbacks();
    props.onSubmit.mockRejectedValue(new TypeError('Failed to fetch'));
    await render(<ResetPassword hasToken {...props} />);

    await submit('long-enough-password');

    expect(await screen.findByRole('alert')).toHaveTextContent(/Can't reach Catzilla/);
    expect(screen.getByLabelText('New password')).toBeOnTheScreen();
  });
});
