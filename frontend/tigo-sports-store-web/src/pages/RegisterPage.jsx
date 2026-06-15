import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { ErrorMessage } from '../components/ErrorMessage';
import { FormInput } from '../components/FormInput';
import { useAuth } from '../hooks/useAuth';
import { bindValidatedForm, useFormValidation } from '../hooks/useFormValidation';
import { paths } from '../routes/paths';
import { registerRules } from '../utils/formRules';

export function RegisterPage() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const validation = useFormValidation(registerRules);
  const [form, setForm] = useState({
    firstName: '', lastName: '', shippingAddress: '', email: '', birthDate: '', password: '',
  });
  const { handleChange, handleBlur } = bindValidatedForm(validation, setForm);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!validation.validate(form)) return;
    setSubmitting(true);
    setError('');
    try {
      await register({
        ...form,
        firstName: form.firstName.trim(),
        lastName: form.lastName.trim(),
        shippingAddress: form.shippingAddress.trim(),
        email: form.email.trim().toLowerCase(),
      });
      navigate(location.state?.from || paths.catalog);
    } catch (err) {
      const fieldMsg = err.data?.fieldErrors?.[0]?.message;
      setError(fieldMsg || err.message);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="page auth-page">
      <h1>Registrarse</h1>
      <form onSubmit={handleSubmit} noValidate>
        <FormInput label="Nombre" name="firstName" value={form.firstName}
          onChange={handleChange} onBlur={handleBlur} error={validation.getFieldError('firstName')}
          required minLength={2} maxLength={100} />
        <FormInput label="Apellido" name="lastName" value={form.lastName}
          onChange={handleChange} onBlur={handleBlur} error={validation.getFieldError('lastName')}
          required minLength={2} maxLength={100} />
        <FormInput label="Dirección de envío" name="shippingAddress" value={form.shippingAddress}
          onChange={handleChange} onBlur={handleBlur} error={validation.getFieldError('shippingAddress')}
          required minLength={5} maxLength={255} />
        <FormInput label="Correo electrónico" name="email" type="email" value={form.email}
          onChange={handleChange} onBlur={handleBlur} error={validation.getFieldError('email')}
          required maxLength={150} />
        <FormInput label="Fecha de nacimiento" name="birthDate" type="date" value={form.birthDate}
          onChange={handleChange} onBlur={handleBlur} error={validation.getFieldError('birthDate')} required />
        <FormInput label="Contraseña" name="password" type="password" value={form.password}
          onChange={handleChange} onBlur={handleBlur} error={validation.getFieldError('password')}
          required minLength={8} maxLength={72} />
        <ErrorMessage message={error} />
        <button type="submit" className="btn btn-primary" disabled={submitting}>
          {submitting ? 'Creando cuenta...' : 'Registrarse'}
        </button>
      </form>
      <p><Link to={paths.login}>¿Ya tienes cuenta? Inicia sesión</Link></p>
    </div>
  );
}
