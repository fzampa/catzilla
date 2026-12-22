import { fireEvent, render, screen } from '@testing-library/react-native';

import { CheckEmail } from './check-email';

describe('CheckEmail', () => {
  it('tells where the link went and leads to sign-in', async () => {
    const onSignIn = jest.fn();
    await render(<CheckEmail email="ana@example.com" onSignIn={onSignIn} />);

    expect(screen.getByText('ana@example.com')).toBeOnTheScreen();
    expect(screen.getByText(/If you already have an account, sign in/)).toBeOnTheScreen();

    await fireEvent.press(screen.getByRole('button', { name: 'Go to sign in' }));
    expect(onSignIn).toHaveBeenCalled();
  });
});
