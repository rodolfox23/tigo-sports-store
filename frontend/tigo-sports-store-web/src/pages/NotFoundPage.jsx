import { Link } from 'react-router-dom';
import { paths } from '../routes/paths';

export function NotFoundPage() {
  return (
    <div className="page">
      <h1>Página no encontrada</h1>
      <p>La ruta solicitada no existe.</p>
      <Link to={paths.catalog} className="btn btn-primary">Volver al catálogo</Link>
    </div>
  );
}
