import { useEffect, useState } from 'react';
import { userApi } from '../api/userApi';
import { ErrorMessage } from '../components/ErrorMessage';
import { FormInput } from '../components/FormInput';
import { Loading } from '../components/Loading';
import { useAuth } from '../hooks/useAuth';
import { bindValidatedForm, useFormValidation } from '../hooks/useFormValidation';
import { profileRules } from '../utils/formRules';

export function ProfilePage() {
  const { token } = useAuth();
  const validation = useFormValidation(profileRules);
  const [form, setForm] = useState(null);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');

  useEffect(() => {
    userApi.getProfile(token)
      .then((data) => setForm({
        firstName: data.firstName,
        lastName: data.lastName,
        shippingAddress: data.shippingAddress,
        birthDate: data.birthDate,
        email: data.email,
      }))
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, [token]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!validation.validate(form)) return;
    setSubmitting(true);
    setError('');
    setMessage('');
    try {
      const updated = await userApi.updateProfile({
        firstName: form.firstName.trim(),
        lastName: form.lastName.trim(),
        shippingAddress: form.shippingAddress.trim(),
        birthDate: form.birthDate,
      }, token);
      setForm((prev) => ({ ...prev, ...updated }));
      setMessage('Perfil actualizado correctamente.');
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) return <Loading />;
  if (!form) return <ErrorMessage message={error} />;

  const { handleChange, handleBlur } = bindValidatedForm(validation, setForm);

  return (
    <div className="page auth-page">
      <h1>Mi perfil</h1>
      <p>Correo: {form.email}</p>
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
        <FormInput label="Fecha de nacimiento" name="birthDate" type="date" value={form.birthDate}
          onChange={handleChange} onBlur={handleBlur} error={validation.getFieldError('birthDate')} required />
        <ErrorMessage message={error} />
        {message && <p className="success-message">{message}</p>}
        <button type="submit" className="btn btn-primary" disabled={submitting}>
          {submitting ? 'Guardando...' : 'Guardar cambios'}
        </button>
      </form>
    </div>
  );
}
