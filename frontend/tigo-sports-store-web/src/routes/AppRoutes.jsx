import { lazy, Suspense } from 'react';
import { Navigate, Route, Routes } from 'react-router-dom';
import { ErrorBoundary } from '../components/ErrorBoundary';
import { GuestRoute } from '../components/GuestRoute';
import { Loading } from '../components/Loading';
import { ProtectedRoute } from '../components/ProtectedRoute';
import { AppLayout } from './AppLayout';
import { paths } from './paths';

const CatalogPage = lazy(() =>
  import('../pages/CatalogPage').then((m) => ({ default: m.CatalogPage })));
const ProductDetailPage = lazy(() =>
  import('../pages/ProductDetailPage').then((m) => ({ default: m.ProductDetailPage })));
const LoginPage = lazy(() =>
  import('../pages/LoginPage').then((m) => ({ default: m.LoginPage })));
const RegisterPage = lazy(() =>
  import('../pages/RegisterPage').then((m) => ({ default: m.RegisterPage })));
const ForgotPasswordPage = lazy(() =>
  import('../pages/ForgotPasswordPage').then((m) => ({ default: m.ForgotPasswordPage })));
const ProfilePage = lazy(() =>
  import('../pages/ProfilePage').then((m) => ({ default: m.ProfilePage })));
const CartPage = lazy(() =>
  import('../pages/CartPage').then((m) => ({ default: m.CartPage })));
const CheckoutPage = lazy(() =>
  import('../pages/CheckoutPage').then((m) => ({ default: m.CheckoutPage })));
const OrdersPage = lazy(() =>
  import('../pages/OrdersPage').then((m) => ({ default: m.OrdersPage })));
const OrderDetailPage = lazy(() =>
  import('../pages/OrderDetailPage').then((m) => ({ default: m.OrderDetailPage })));
const NotFoundPage = lazy(() =>
  import('../pages/NotFoundPage').then((m) => ({ default: m.NotFoundPage })));
const ResetPasswordPage = lazy(() =>
  import('../pages/ResetPasswordPage').then((m) => ({ default: m.ResetPasswordPage })));

function PageLoader() {
  return <Loading />;
}

export function AppRoutes() {
  return (
    <ErrorBoundary>
      <Suspense fallback={<PageLoader />}>
        <Routes>
          <Route element={<AppLayout />}>
            <Route index element={<Navigate to={paths.catalog} replace />} />
            <Route path={paths.catalog} element={<CatalogPage />} />
            <Route path={`${paths.catalog}/:id`} element={<ProductDetailPage />} />
            <Route path={paths.login} element={<GuestRoute><LoginPage /></GuestRoute>} />
            <Route path={paths.register} element={<GuestRoute><RegisterPage /></GuestRoute>} />
            <Route path={paths.forgotPassword} element={<GuestRoute><ForgotPasswordPage /></GuestRoute>} />
            <Route path={paths.resetPassword} element={<GuestRoute><ResetPasswordPage /></GuestRoute>} />
            <Route path={paths.profile} element={<ProtectedRoute><ProfilePage /></ProtectedRoute>} />
            <Route path={paths.cart} element={<ProtectedRoute><CartPage /></ProtectedRoute>} />
            <Route path={paths.checkout} element={<ProtectedRoute><CheckoutPage /></ProtectedRoute>} />
            <Route path={paths.orders} element={<ProtectedRoute><OrdersPage /></ProtectedRoute>} />
            <Route path={`${paths.orders}/:orderId`} element={<ProtectedRoute><OrderDetailPage /></ProtectedRoute>} />
            <Route path="*" element={<NotFoundPage />} />
          </Route>
        </Routes>
      </Suspense>
    </ErrorBoundary>
  );
}
