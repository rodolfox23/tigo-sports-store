import { useState } from 'react';
import { Link } from 'react-router-dom';
import { authApi } from '../api/authApi';
import { ErrorMessage } from '../components/ErrorMessage';
import { FormInput } from '../components/FormInput';
import { useFormValidation } from '../hooks/useFormValidation';
import { paths } from '../routes/paths';
import { translateApiMessage } from '../utils/apiMessages';
import { forgotPasswordRules } from '../utils/formRules';

export function ForgotPasswordPage() {
  const validation = useFormValidation(forgotPasswordRules);
  const [email, setEmail] = useState('');
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!validation.validate({ email })) return;
    setSubmitting(true);
    setError('');
    setMessage('');
    try {
      const response = await authApi.forgotPassword({ email: email.trim().toLowerCase() });
      const rawMessage = response.message || response.data;
      setMessage(translateApiMessage(rawMessage));
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="page auth-page">
      <h1>Recuperar contraseña</h1>
      <form onSubmit={handleSubmit} noValidate>
        <FormInput label="Correo electrónico" name="email" type="email" value={email}
          onChange={(e) => {
            setEmail(e.target.value);
            validation.onFieldChange('email', e.target.value);
          }}
          onBlur={(e) => validation.onFieldBlur('email', e.target.value)}
          error={validation.getFieldError('email')}
          required maxLength={150} />
        <ErrorMessage message={error} />
        {message && (
          <p className="success-message">
            {message} Revisa tu bandeja de entrada o Mailpit en desarrollo (http://localhost:8025).
          </p>
        )}
        <button type="submit" className="btn btn-primary" disabled={submitting}>
          {submitting ? 'Enviando...' : 'Enviar enlace de recuperación'}
        </button>
      </form>
      <p><Link to={paths.login}>Volver a iniciar sesión</Link></p>
    </div>
  );
}
