import { describe, expect, it } from 'vitest';
import { formatCurrency } from './formatCurrency';

describe('formatCurrency', () => {
  it('formats amounts as USD currency in Spanish locale', () => {
    expect(formatCurrency(19.99)).toBe('19,99\u00a0US$');
    expect(formatCurrency(0)).toBe('0,00\u00a0US$');
  });

  it('handles nullish values as zero', () => {
    expect(formatCurrency(null)).toBe('0,00\u00a0US$');
    expect(formatCurrency(undefined)).toBe('0,00\u00a0US$');
  });
});
