import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { orderApi } from '../api/orderApi';
import { ErrorMessage } from '../components/ErrorMessage';
import { Loading } from '../components/Loading';
import { useAuth } from '../hooks/useAuth';
import { paths } from '../routes/paths';
import { formatDateTime } from '../utils/dateUtils';
import { formatCurrency } from '../utils/formatCurrency';
import { translateOrderStatus } from '../utils/orderStatus';

export function OrdersPage() {
  const { token } = useAuth();
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    orderApi.list(token)
      .then(setOrders)
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, [token]);

  if (loading) return <Loading />;

  return (
    <div className="page">
      <h1>Mis pedidos</h1>
      <ErrorMessage message={error} />
      {!orders.length ? (
        <p>Aún no tienes pedidos. <Link to={paths.catalog}>Ir a comprar</Link></p>
      ) : (
        <div className="orders-list">
          {orders.map((order) => (
            <Link key={order.id} to={paths.orderDetail(order.id)} className="order-card">
              <div>
                <strong>{order.orderNumber}</strong>
                <span>{translateOrderStatus(order.status)}</span>
              </div>
              <div>
                <span>{formatDateTime(order.createdAt)}</span>
                <strong>{formatCurrency(order.totalAmount)}</strong>
              </div>
            </Link>
          ))}
        </div>
      )}
    </div>
  );
}
