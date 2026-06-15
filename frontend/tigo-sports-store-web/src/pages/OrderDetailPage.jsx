import { useEffect, useState } from 'react';
import { Link, useLocation, useParams } from 'react-router-dom';
import { orderApi } from '../api/orderApi';
import { ErrorMessage } from '../components/ErrorMessage';
import { Loading } from '../components/Loading';
import { useAuth } from '../hooks/useAuth';
import { paths } from '../routes/paths';
import { formatDateTime } from '../utils/dateUtils';
import { formatCurrency } from '../utils/formatCurrency';
import { translateOrderStatus } from '../utils/orderStatus';

export function OrderDetailPage() {
  const { orderId } = useParams();
  const { token } = useAuth();
  const location = useLocation();
  const [order, setOrder] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    orderApi.getById(orderId, token)
      .then(setOrder)
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, [orderId, token]);

  if (loading) return <Loading />;
  if (!order) return <ErrorMessage message={error || 'Pedido no encontrado.'} />;

  return (
    <div className="page">
      <Link to={paths.orders}>&larr; Volver a mis pedidos</Link>
      {location.state?.success && (
        <p className="success-message">¡Pedido confirmado! Número: {location.state.orderNumber || order.orderNumber}</p>
      )}
      <h1>Pedido {order.orderNumber}</h1>
      <p>Estado: {translateOrderStatus(order.status)}</p>
      <p>Envío: {order.shippingAddress}</p>
      <p>Fecha: {formatDateTime(order.createdAt)}</p>
      <h2>Artículos</h2>
      <div className="order-items">
        {order.items.map((item, index) => (
          <div key={index} className="order-item-row">
            <span>{item.productName} x{item.quantity}</span>
            <span>{formatCurrency(item.subtotal)}</span>
          </div>
        ))}
      </div>
      <p><strong>Total: {formatCurrency(order.totalAmount)}</strong></p>
    </div>
  );
}
