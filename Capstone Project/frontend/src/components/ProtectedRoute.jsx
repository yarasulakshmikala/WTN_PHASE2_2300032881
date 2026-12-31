import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { LoadingSpinner } from './UI';

export default function ProtectedRoute({ children, roles }) {
  const { user, loading } = useAuth();
  const location = useLocation();

  if (loading) return <LoadingSpinner label="Checking session..." />;
  if (!user) return <Navigate to="/login" state={{ from: location.pathname }} replace />;
  if (roles && !roles.includes(user.role)) {
    const fallback = user.role === 'ADMIN' ? '/admin/dashboard' : user.role === 'FARMER' ? '/farmer/dashboard' : '/buyer/dashboard';
    return <Navigate to={fallback} replace />;
  }
  return children;
}
