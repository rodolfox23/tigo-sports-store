import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { cartApi } from '../api/cartApi';
import { orderApi } from '../api/orderApi';
import { userApi } from '../api/userApi';
import { ErrorMessage } from '../components/ErrorMessage';
import { FormInput } from '../components/FormInput';
import { Loading } from '../components/Loading';
import { useAuth } from '../hooks/useAuth';
import { useFormValidation } from '../hooks/useFormValidation';
import { paths } from '../routes/paths';
import { checkoutRules } from '../utils/formRules';
import { formatCurrency } from '../utils/formatCurrency';

export function CheckoutPage() {
  const { token } = useAuth();
  const navigate = useNavigate();
  const validation = useFormValidation(checkoutRules);
  const [cart, setCart] = useState(null);
  const [shippingAddress, setShippingAddress] = useState('');
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([cartApi.get(token), userApi.getProfile(token)])
      .then(([cartData, profile]) => {
        setCart(cartData);
        setShippingAddress(profile.shippingAddress);
      })
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, [token]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!validation.validate({ shippingAddress })) return;
    if (!cart?.items?.length) {
      setError('El carrito está vacío.');
      return;
    }
    setSubmitting(true);
    setError('');
    try {
      const order = await orderApi.checkout({ shippingAddress: shippingAddress.trim() }, token);
      navigate(paths.orderDetail(order.id), { state: { success: true, orderNumber: order.orderNumber } });
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) return <Loading />;

  return (
    <div className="page auth-page">
      <h1>Finalizar compra</h1>
      {cart && (
        <p>Total del pedido: <strong>{formatCurrency(cart.totalAmount)}</strong> ({cart.totalItems} artículos)</p>
      )}
      <form onSubmit={handleSubmit} noValidate>
        <FormInput label="Dirección de envío" name="shippingAddress" value={shippingAddress}
          onChange={(e) => {
            setShippingAddress(e.target.value);
            validation.onFieldChange('shippingAddress', e.target.value);
          }}
          onBlur={(e) => validation.onFieldBlur('shippingAddress', e.target.value)}
          error={validation.getFieldError('shippingAddress')}
          required minLength={5} maxLength={255} />
        <ErrorMessage message={error} />
        <button type="submit" className="btn btn-primary"
          disabled={submitting || !cart?.items?.length}>
          {submitting ? 'Procesando...' : 'Confirmar pedido'}
        </button>
      </form>
    </div>
  );
}
