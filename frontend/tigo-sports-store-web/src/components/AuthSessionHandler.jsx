import { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { setUnauthorizedHandler } from '../api/httpClient';
import { useAuth } from '../hooks/useAuth';
import { paths } from '../routes/paths';

export function AuthSessionHandler({ children }) {
  const navigate = useNavigate();
  const { logout } = useAuth();

  useEffect(() => {
    setUnauthorizedHandler(() => {
      logout();
      navigate(paths.login, { replace: true, state: { sessionExpired: true } });
    });
    return () => setUnauthorizedHandler(null);
  }, [logout, navigate]);

  return children;
}
