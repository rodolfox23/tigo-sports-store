import { useCallback, useState } from 'react';
import { validateField } from '../utils/validators';

export function useFormValidation(rules) {
  const [errors, setErrors] = useState({});
  const [touched, setTouched] = useState({});
  const [submitted, setSubmitted] = useState(false);

  const validateAll = useCallback((formData) => {
    const nextErrors = {};
    Object.entries(rules).forEach(([field, fieldRules]) => {
      const error = validateField(formData?.[field], fieldRules);
      if (error) nextErrors[field] = error;
    });
    setErrors(nextErrors);
    return Object.keys(nextErrors).length === 0;
  }, [rules]);

  const validateSingle = useCallback((field, value) => {
    const fieldRules = rules[field];
    if (!fieldRules) return;

    const error = validateField(value, fieldRules);
    setErrors((prev) => {
      if (!error) {
        const { [field]: _, ...rest } = prev;
        return rest;
      }
      return { ...prev, [field]: error };
    });
  }, [rules]);

  const onFieldBlur = useCallback((field, value) => {
    setTouched((prev) => ({ ...prev, [field]: true }));
    validateSingle(field, value);
  }, [validateSingle]);

  const onFieldChange = useCallback((field, value) => {
    if (submitted || touched[field]) {
      validateSingle(field, value);
    }
  }, [submitted, touched, validateSingle]);

  const getFieldError = useCallback((field) => {
    if (!submitted && !touched[field]) return '';
    return errors[field] || '';
  }, [submitted, touched, errors]);

  const validate = useCallback((formData) => {
    setSubmitted(true);
    return validateAll(formData);
  }, [validateAll]);

  const isValid = useCallback(
    (formData) => Object.entries(rules).every(
      ([field, fieldRules]) => !validateField(formData?.[field], fieldRules),
    ),
    [rules],
  );

  return {
    isValid,
    validate,
    getFieldError,
    onFieldBlur,
    onFieldChange,
  };
}

/** Wire native inputs to form state + validation (multi-field forms). */
export function bindValidatedForm(validation, setForm) {
  return {
    handleChange: (e) => {
      const { name, value } = e.target;
      setForm((prev) => ({ ...prev, [name]: value }));
      validation.onFieldChange(name, value);
    },
    handleBlur: (e) => {
      validation.onFieldBlur(e.target.name, e.target.value);
    },
  };
}
