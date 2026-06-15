import { Link } from 'react-router-dom';
import { paths } from '../routes/paths';
import { formatCurrency } from '../utils/formatCurrency';

export function ProductCard({ product, onAddToCart }) {
  return (
    <article className="product-card">
      <img src={product.imageUrl || '/favicon.svg'} alt={product.name} />
      <h3>{product.name}</h3>
      <p className="product-desc">{product.description}</p>
      <div className="product-meta">
        <strong>{formatCurrency(product.price)}</strong>
        <span>Stock: {product.stock}</span>
      </div>
      <div className="product-actions">
        <Link to={paths.productDetail(product.id)} className="btn btn-secondary">Ver detalle</Link>
        {onAddToCart && product.stock > 0 && (
          <button type="button" className="btn btn-primary" onClick={() => onAddToCart(product.id)}>
            Agregar
          </button>
        )}
      </div>
    </article>
  );
}
