import { validationMessages } from './validationMessages';

export function isRequired(value) {
  return value !== null && value !== undefined && String(value).trim() !== '';
}

export function isValidEmail(value) {
  if (!isRequired(value)) return false;
  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value.trim());
}

export function hasMinLength(value, min) {
  return isRequired(value) && value.trim().length >= min;
}

export function hasMaxLength(value, max) {
  return !value || value.trim().length <= max;
}

export function isAdult(birthDate) {
  if (!birthDate) return false;
  const birth = new Date(birthDate);
  const today = new Date();
  let age = today.getFullYear() - birth.getFullYear();
  const monthDiff = today.getMonth() - birth.getMonth();
  if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birth.getDate())) {
    age -= 1;
  }
  return age >= 18;
}

export function isStrongPassword(password) {
  if (!password || password.length < 8 || password.length > 72) return false;
  return /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).+$/.test(password);
}

export function isValidQuantity(value) {
  const num = Number(value);
  return Number.isInteger(num) && num >= 1 && num <= 99;
}

export function validateField(value, rules) {
  if (rules.required && !isRequired(value)) {
    return validationMessages.REQUIRED_FIELD;
  }
  if (rules.email && value && !isValidEmail(value)) {
    return validationMessages.INVALID_EMAIL;
  }
  if (rules.minLength && value && !hasMinLength(value, rules.minLength)) {
    return validationMessages.MIN_LENGTH_NOT_MET;
  }
  if (rules.maxLength && value && !hasMaxLength(value, rules.maxLength)) {
    return validationMessages.MAX_LENGTH_EXCEEDED;
  }
  if (rules.adult && value && !isAdult(value)) {
    return validationMessages.USER_MUST_BE_ADULT;
  }
  if (rules.strongPassword && value && !isStrongPassword(value)) {
    return validationMessages.PASSWORD_INVALID;
  }
  if (rules.quantity && value !== undefined && value !== '' && !isValidQuantity(value)) {
    return validationMessages.INVALID_QUANTITY;
  }
  return '';
}
