import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { cartApi } from '../api/cartApi';
import { productApi } from '../api/productApi';
import { ErrorMessage } from '../components/ErrorMessage';
import { Loading } from '../components/Loading';
import { ProductCard } from '../components/ProductCard';
import { useAuth } from '../hooks/useAuth';
import { paths } from '../routes/paths';

export function CatalogPage() {
  const { token, isAuthenticated } = useAuth();
  const [products, setProducts] = useState([]);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  const loadProducts = async (term = '') => {
    setLoading(true);
    setError('');
    try {
      const data = await productApi.list(term);
      setProducts(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadProducts();
  }, []);

  const handleSearch = (e) => {
    e.preventDefault();
    loadProducts(search.trim());
  };

  const handleAddToCart = async (productId) => {
    if (!isAuthenticated) {
      navigate(paths.login, { state: { from: paths.catalog } });
      return;
    }
    try {
      await cartApi.addItem({ productId, quantity: 1 }, token);
      navigate(paths.cart);
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="page">
      <h1>Catálogo deportivo</h1>
      <form className="search-form" onSubmit={handleSearch}>
        <input
          type="search"
          placeholder="Buscar productos..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          minLength={2}
          maxLength={100}
        />
        <button type="submit" className="btn btn-primary">Buscar</button>
      </form>
      <ErrorMessage message={error} />
      {loading ? (
        <Loading />
      ) : (
        <div className="product-grid">
          {products.map((product) => (
            <ProductCard key={product.id} product={product}
              onAddToCart={isAuthenticated ? handleAddToCart : undefined} />
          ))}
        </div>
      )}
      {!loading && products.length === 0 && <p>No se encontraron productos.</p>}
      {!isAuthenticated && (
        <p><Link to={paths.register}>Crea una cuenta</Link> para agregar productos al carrito.</p>
      )}
    </div>
  );
}
