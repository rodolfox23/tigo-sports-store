import { renderHook, act } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import { useFormValidation } from './useFormValidation';
import { loginRules, registerRules } from '../utils/formRules';

describe('useFormValidation', () => {
  it('marks invalid login data and clears errors when valid', () => {
    const { result } = renderHook(() => useFormValidation(loginRules));

    expect(result.current.isValid({ email: '', password: '' })).toBe(false);
    expect(result.current.getFieldError('email')).toBe('');

    let isFormValid;
    act(() => {
      isFormValid = result.current.validate({ email: '', password: '' });
    });

    expect(isFormValid).toBe(false);
    expect(result.current.getFieldError('email')).toBeTruthy();
    expect(result.current.getFieldError('password')).toBeTruthy();

    act(() => {
      isFormValid = result.current.validate({
        email: 'user@example.com',
        password: 'Password1',
      });
    });

    expect(isFormValid).toBe(true);
    expect(result.current.getFieldError('email')).toBe('');
    expect(result.current.getFieldError('password')).toBe('');
    expect(result.current.isValid({
      email: 'user@example.com',
      password: 'Password1',
    })).toBe(true);
  });

  it('shows field error after blur', () => {
    const { result } = renderHook(() => useFormValidation(registerRules));

    act(() => {
      result.current.onFieldBlur('firstName', 'd');
    });

    expect(result.current.getFieldError('firstName')).toBe('El valor es demasiado corto.');
    expect(result.current.getFieldError('lastName')).toBe('');
  });

  it('revalidates touched field on change', () => {
    const { result } = renderHook(() => useFormValidation(registerRules));

    act(() => {
      result.current.onFieldBlur('firstName', 'd');
    });

    act(() => {
      result.current.onFieldChange('firstName', 'Juan');
    });

    expect(result.current.getFieldError('firstName')).toBe('');
  });
});
