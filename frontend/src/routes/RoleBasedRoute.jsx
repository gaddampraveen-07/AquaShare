import { Navigate, Outlet } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';

export default function RoleBasedRoute({ allowedRoles = [] }) {
  const { user } = useAuth();
  const hasAccess = user?.roles?.some((r) => allowedRoles.includes(r));
  if (!hasAccess) return <Navigate to="/unauthorized" replace />;
  return <Outlet />;
}
