import { BrowserRouter } from 'react-router-dom';
import { AuthSessionHandler } from './components/AuthSessionHandler';
import { AuthProvider } from './context/AuthContext';
import { AppRoutes } from './routes/AppRoutes';

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <AuthSessionHandler>
          <AppRoutes />
        </AuthSessionHandler>
      </AuthProvider>
    </BrowserRouter>
  );
}

export default App;
