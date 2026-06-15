import { describe, expect, it } from 'vitest';
import {
  isAdult,
  isRequired,
  isStrongPassword,
  isValidEmail,
  isValidQuantity,
  validateField,
} from './validators';

describe('validators', () => {
  it('validates required fields', () => {
    expect(isRequired('')).toBe(false);
    expect(isRequired('  ')).toBe(false);
    expect(isRequired('Juan')).toBe(true);
  });

  it('validates email format', () => {
    expect(isValidEmail('user@example.com')).toBe(true);
    expect(isValidEmail('invalid-email')).toBe(false);
  });

  it('validates adult birth date', () => {
    expect(isAdult('2010-01-01')).toBe(false);
    expect(isAdult('1990-05-15')).toBe(true);
  });

  it('validates strong password rules', () => {
    expect(isStrongPassword('Password1')).toBe(true);
    expect(isStrongPassword('weak')).toBe(false);
    expect(isStrongPassword('password1')).toBe(false);
  });

  it('validates cart quantity range', () => {
    expect(isValidQuantity(1)).toBe(true);
    expect(isValidQuantity(99)).toBe(true);
    expect(isValidQuantity(0)).toBe(false);
    expect(isValidQuantity(100)).toBe(false);
  });

  it('returns field errors through validateField', () => {
    expect(validateField('', { required: true })).not.toBe('');
    expect(validateField('user@test.com', { required: true, email: true })).toBe('');
    expect(validateField('bad', { email: true })).not.toBe('');
  });
});
