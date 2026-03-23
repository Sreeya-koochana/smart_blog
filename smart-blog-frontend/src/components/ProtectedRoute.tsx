import { Navigate, useLocation } from 'react-router-dom'
import { useAuth } from '../state/auth'

export default function ProtectedRoute({
  children,
  requireRole,
}: {
  children: React.ReactNode
  requireRole?: string
}) {
  const auth = useAuth()
  const loc = useLocation()

  if (!auth.isAuthenticated) {
    return <Navigate to="/login" replace state={{ from: loc.pathname }} />
  }
  if (requireRole && !auth.hasRole(requireRole)) {
    return <Navigate to="/" replace />
  }
  return <>{children}</>
}

