import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../state/auth'

export default function LoginPage() {
  const auth = useAuth()
  const nav = useNavigate()
  const loc = useLocation() as any

  const [username, setUsername] = useState('admin')
  const [password, setPassword] = useState('admin12345')
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)

  return (
    <div className="mx-auto max-w-md rounded-xl border bg-white p-6">
      <h1 className="text-xl font-semibold">Login</h1>
      <p className="mt-1 text-sm text-slate-600">Use your account to access create/edit features.</p>

      {error && <div className="mt-4 rounded-md border border-red-200 bg-red-50 p-3 text-sm text-red-700">{error}</div>}

      <form
        className="mt-6 space-y-4"
        onSubmit={async (e) => {
          e.preventDefault()
          setError(null)
          setBusy(true)
          try {
            await auth.login(username, password)
            const from = loc?.state?.from ?? '/'
            nav(from, { replace: true })
          } catch (err: any) {
            const msg = err?.response?.data?.message
            const noConnection = !err?.response && (err?.message?.includes('Network') || err?.code === 'ERR_NETWORK')
            setError(noConnection ? 'Cannot connect to server. Is the backend running on port 8080?' : (msg ?? 'Login failed'))
          } finally {
            setBusy(false)
          }
        }}
      >
        <div>
          <label className="text-sm font-medium">Username</label>
          <input
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            className="mt-1 w-full rounded-md border border-slate-200 px-3 py-2 outline-none focus:ring-2 focus:ring-slate-300"
            placeholder="username"
          />
        </div>
        <div>
          <label className="text-sm font-medium">Password</label>
          <input
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            type="password"
            className="mt-1 w-full rounded-md border border-slate-200 px-3 py-2 outline-none focus:ring-2 focus:ring-slate-300"
            placeholder="password"
          />
        </div>

        <button
          disabled={busy}
          className="w-full rounded-md bg-slate-900 px-3 py-2 font-medium text-white disabled:opacity-60"
        >
          {busy ? 'Signing in...' : 'Login'}
        </button>
      </form>

      <p className="mt-4 text-sm text-slate-600">
        No account?{' '}
        <Link to="/register" className="font-medium text-slate-900 underline">
          Register
        </Link>
      </p>
    </div>
  )
}

