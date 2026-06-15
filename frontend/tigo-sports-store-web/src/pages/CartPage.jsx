import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { cartApi } from '../api/cartApi';
import { CartItem } from '../components/CartItem';
import { ErrorMessage } from '../components/ErrorMessage';
import { Loading } from '../components/Loading';
import { useAuth } from '../hooks/useAuth';
import { paths } from '../routes/paths';
import { cartRules } from '../utils/formRules';
import { formatCurrency } from '../utils/formatCurrency';
import { validateField } from '../utils/validators';

export function CartPage() {
  const { token } = useAuth();
  const [cart, setCart] = useState(null);
  const [loading, setLoading] = useState(true);
  const [updating, setUpdating] = useState(false);
  const [error, setError] = useState('');

  const loadCart = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      setCart(await cartApi.get(token));
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }, [token]);

  useEffect(() => { loadCart(); }, [loadCart]);

  const handleUpdate = async (itemId, quantity) => {
    const qtyError = validateField(quantity, cartRules.quantity);
    if (qtyError) {
      setError(qtyError);
      return;
    }
    setUpdating(true);
    try {
      setCart(await cartApi.updateItem(itemId, { quantity }, token));
    } catch (err) {
      setError(err.message);
    } finally {
      setUpdating(false);
    }
  };

  const handleRemove = async (itemId) => {
    setUpdating(true);
    try {
      setCart(await cartApi.removeItem(itemId, token));
    } catch (err) {
      setError(err.message);
    } finally {
      setUpdating(false);
    }
  };

  if (loading) return <Loading />;

  return (
    <div className="page">
      <h1>Carrito de compras</h1>
      <ErrorMessage message={error} />
      {!cart?.items?.length ? (
        <p>Tu carrito está vacío. <Link to={paths.catalog}>Ver catálogo</Link></p>
      ) : (
        <>
          <div className="cart-list">
            {cart.items.map((item) => (
              <CartItem key={item.id} item={item} onUpdate={handleUpdate}
                onRemove={handleRemove} updating={updating} />
            ))}
          </div>
          <div className="cart-summary">
            <p>Total de artículos: {cart.totalItems}</p>
            <p><strong>Total: {formatCurrency(cart.totalAmount)}</strong></p>
            <Link to={paths.checkout} className="btn btn-primary">Ir a pagar</Link>
          </div>
        </>
      )}
    </div>
  );
}
