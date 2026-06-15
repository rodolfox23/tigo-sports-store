import { useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { authApi } from '../api/authApi';
import { ErrorMessage } from '../components/ErrorMessage';
import { FormInput } from '../components/FormInput';
import { bindValidatedForm, useFormValidation } from '../hooks/useFormValidation';
import { paths } from '../routes/paths';
import { translateApiMessage } from '../utils/apiMessages';
import { resetPasswordRules } from '../utils/formRules';

export function ResetPasswordPage() {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const token = searchParams.get('token') ?? '';
  const validation = useFormValidation(resetPasswordRules);
  const [form, setForm] = useState({ password: '', confirmPassword: '' });
  const { handleChange, handleBlur } = bindValidatedForm(validation, setForm);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!token.trim()) {
      setError('El enlace de recuperación no es válido. Solicita uno nuevo.');
      return;
    }
    if (!validation.validate(form)) return;
    if (form.password !== form.confirmPassword) {
      setError('Las contraseñas no coinciden.');
      return;
    }

    setSubmitting(true);
    setError('');
    setMessage('');
    try {
      const response = await authApi.resetPassword({ token: token.trim(), password: form.password });
      const rawMessage = response.message || response.data;
      setMessage(translateApiMessage(rawMessage));
      setTimeout(() => navigate(paths.login), 2000);
    } catch (err) {
      setError(translateApiMessage(err.message));
    } finally {
      setSubmitting(false);
    }
  };

  if (!token.trim()) {
    return (
      <div className="page auth-page">
        <h1>Restablecer contraseña</h1>
        <ErrorMessage message="El enlace de recuperación no es válido o expiró." />
        <p><Link to={paths.forgotPassword}>Solicitar nuevo enlace</Link></p>
      </div>
    );
  }

  return (
    <div className="page auth-page">
      <h1>Restablecer contraseña</h1>
      <form onSubmit={handleSubmit} noValidate>
        <FormInput label="Nueva contraseña" name="password" type="password" value={form.password}
          onChange={handleChange} onBlur={handleBlur}
          error={validation.getFieldError('password')}
          required maxLength={72} autoComplete="new-password" />
        <FormInput label="Confirmar contraseña" name="confirmPassword" type="password"
          value={form.confirmPassword}
          onChange={handleChange} onBlur={handleBlur}
          error={validation.getFieldError('confirmPassword')}
          required maxLength={72} autoComplete="new-password" />
        <ErrorMessage message={error} />
        {message && <p className="success-message">{message}</p>}
        <button type="submit" className="btn btn-primary" disabled={submitting}>
          {submitting ? 'Guardando...' : 'Guardar nueva contraseña'}
        </button>
      </form>
      <p><Link to={paths.login}>Volver a iniciar sesión</Link></p>
    </div>
  );
}
