import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import { paths } from '../routes/paths';

export function Navbar() {
  const { isAuthenticated, logout, auth } = useAuth();
  const navigate = useNavigate();

  const navLinks = isAuthenticated
    ? [
        { label: 'Catálogo', to: paths.catalog },
        { label: 'Carrito', to: paths.cart },
        { label: 'Órdenes', to: paths.orders },
        { label: 'Perfil', to: paths.profile },
      ]
    : [
        { label: 'Catálogo', to: paths.catalog },
        { label: 'Iniciar sesión', to: paths.login },
        { label: 'Registrarse', to: paths.register },
      ];

  const handleLogout = () => {
    logout();
    navigate(paths.login);
  };

  return (
    <nav className="navbar">
      <Link to={paths.catalog} className="brand">Tigo Sports Store</Link>
      <div className="nav-links">
        {navLinks.map((link) => (
          <Link key={link.to} to={link.to}>{link.label}</Link>
        ))}
        {isAuthenticated && (
          <>
            <span className="nav-user">{auth?.email}</span>
            <button type="button" onClick={handleLogout} className="btn-link">Salir</button>
          </>
        )}
      </div>
    </nav>
  );
}
