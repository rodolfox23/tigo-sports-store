import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { productApi } from '../api/productApi';
import { cartApi } from '../api/cartApi';
import { ErrorMessage } from '../components/ErrorMessage';
import { Loading } from '../components/Loading';
import { useAuth } from '../hooks/useAuth';
import { useFormValidation } from '../hooks/useFormValidation';
import { paths } from '../routes/paths';
import { cartRules } from '../utils/formRules';
import { formatCurrency } from '../utils/formatCurrency';

export function ProductDetailPage() {
  const { id } = useParams();
  const { token, isAuthenticated } = useAuth();
  const validation = useFormValidation(cartRules);
  const [product, setProduct] = useState(null);
  const [quantity, setQuantity] = useState(1);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');

  const returnTo = paths.productDetail(id);

  useEffect(() => {
    productApi.getById(id)
      .then(setProduct)
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, [id]);

  const handleAdd = async () => {
    if (!isAuthenticated) return;
    if (!validation.validate({ quantity: String(quantity) })) return;
    setError('');
    setMessage('');
    try {
      await cartApi.addItem({ productId: Number(id), quantity: Number(quantity) }, token);
      setMessage('Producto agregado al carrito.');
    } catch (err) {
      setError(err.message);
    }
  };

  if (loading) return <Loading />;
  if (!product) return <ErrorMessage message={error || 'Producto no encontrado.'} />;

  return (
    <div className="page product-detail">
      <Link to={paths.catalog}>&larr; Volver al catálogo</Link>
      <img src={product.imageUrl || '/favicon.svg'} alt={product.name} />
      <h1>{product.name}</h1>
      <p>{product.description}</p>
      <p><strong>{formatCurrency(product.price)}</strong> · Stock: {product.stock}</p>

      {product.stock === 0 && <p className="field-error">Sin stock disponible.</p>}

      {isAuthenticated && product.stock > 0 && (
        <div className="add-cart-row">
          <input
            type="number"
            min="1"
            max="99"
            value={quantity}
            onChange={(e) => {
              setQuantity(e.target.value);
              validation.onFieldChange('quantity', e.target.value);
            }}
            onBlur={(e) => validation.onFieldBlur('quantity', e.target.value)}
            aria-invalid={Boolean(validation.getFieldError('quantity'))}
          />
          <button type="button" className="btn btn-primary" onClick={handleAdd}>Agregar al carrito</button>
        </div>
      )}

      {!isAuthenticated && product.stock > 0 && (
        <div className="auth-prompt">
          <p>Inicia sesión para agregar este producto al carrito.</p>
          <div className="add-cart-row">
            <Link to={paths.login} state={{ from: returnTo }} className="btn btn-primary">
              Iniciar sesión
            </Link>
            <Link to={paths.register} state={{ from: returnTo }} className="btn btn-secondary">
              Crear cuenta
            </Link>
          </div>
        </div>
      )}

      {validation.getFieldError('quantity') && (
        <span className="field-error" role="alert">{validation.getFieldError('quantity')}</span>
      )}
      <ErrorMessage message={error} />
      {message && <p className="success-message">{message}</p>}
    </div>
  );
}
