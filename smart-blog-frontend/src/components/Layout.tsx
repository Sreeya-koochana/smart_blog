import { Link, Outlet } from 'react-router-dom'
import { useAuth } from '../state/auth'

export default function Layout() {
  const auth = useAuth()

  return (
    <div className="min-h-full bg-slate-50 text-slate-900">
      <header className="border-b bg-white">
        <div className="mx-auto flex max-w-6xl items-center justify-between px-4 py-3">
          <Link to="/" className="font-semibold tracking-tight">
            AI Smart Blog
          </Link>
          <nav className="flex items-center gap-3 text-sm">
            <Link to="/" className="hover:underline">
              Home
            </Link>
            {auth.isAuthenticated && (
              <Link to="/blogs/new" className="hover:underline">
                Create
              </Link>
            )}
            {auth.isAuthenticated && (
              <Link to="/profile" className="hover:underline">
                Profile
              </Link>
            )}
            {auth.isAuthenticated && auth.hasRole('ROLE_ADMIN') && (
              <Link to="/admin" className="hover:underline">
                Admin
              </Link>
            )}
            {!auth.isAuthenticated ? (
              <>
                <Link to="/login" className="hover:underline">
                  Login
                </Link>
                <Link to="/register" className="rounded-md bg-slate-900 px-3 py-1.5 text-white">
                  Register
                </Link>
              </>
            ) : (
              <button
                onClick={auth.logout}
                className="rounded-md border border-slate-200 bg-white px-3 py-1.5 hover:bg-slate-50"
              >
                Logout
              </button>
            )}
          </nav>
        </div>
      </header>
      <main className="mx-auto max-w-6xl px-4 py-6">
        <Outlet />
      </main>
    </div>
  )
}

