import { render, screen } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import { ErrorMessage } from './ErrorMessage';

describe('ErrorMessage', () => {
  it('renders nothing when message is empty', () => {
    const { container } = render(<ErrorMessage message="" />);
    expect(container.firstChild).toBeNull();
  });

  it('renders alert with message text', () => {
    render(<ErrorMessage message="Invalid credentials." />);
    expect(screen.getByRole('alert')).toHaveTextContent('Invalid credentials.');
  });
});
