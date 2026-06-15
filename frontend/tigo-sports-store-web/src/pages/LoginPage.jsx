import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { ErrorMessage } from '../components/ErrorMessage';
import { FormInput } from '../components/FormInput';
import { useAuth } from '../hooks/useAuth';
import { bindValidatedForm, useFormValidation } from '../hooks/useFormValidation';
import { paths } from '../routes/paths';
import { loginRules } from '../utils/formRules';

export function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const validation = useFormValidation(loginRules);
  const [form, setForm] = useState({ email: '', password: '' });
  const { handleChange, handleBlur } = bindValidatedForm(validation, setForm);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  const sessionExpired = location.state?.sessionExpired;

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!validation.validate(form)) return;
    setSubmitting(true);
    setError('');
    try {
      await login({ email: form.email.trim().toLowerCase(), password: form.password });
      navigate(location.state?.from || paths.catalog);
    } catch (err) {
      setError(err.message || 'Credenciales inválidas.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="page auth-page">
      <h1>Iniciar sesión</h1>
      {sessionExpired && (
        <p className="error-message">Tu sesión expiró. Inicia sesión de nuevo.</p>
      )}
      <form onSubmit={handleSubmit} noValidate>
        <FormInput label="Correo electrónico" name="email" type="email" value={form.email}
          onChange={handleChange} onBlur={handleBlur} error={validation.getFieldError('email')}
          required maxLength={150} />
        <FormInput label="Contraseña" name="password" type="password" value={form.password}
          onChange={handleChange} onBlur={handleBlur} error={validation.getFieldError('password')}
          required minLength={8} maxLength={72} />
        <ErrorMessage message={error} />
        <button type="submit" className="btn btn-primary" disabled={submitting}>
          {submitting ? 'Ingresando...' : 'Iniciar sesión'}
        </button>
      </form>
      <p><Link to={paths.register}>Crear cuenta</Link> · <Link to={paths.forgotPassword}>¿Olvidaste tu contraseña?</Link></p>
    </div>
  );
}
