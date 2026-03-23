import { useAuth } from '../state/auth'

export default function ProfilePage() {
  const auth = useAuth()
  return (
    <div className="mx-auto max-w-xl rounded-xl border bg-white p-5">
      <h1 className="text-xl font-semibold">Profile</h1>
      <div className="mt-4 space-y-2 text-sm">
        <div>
          <span className="font-medium">Username:</span> {auth.username}
        </div>
        <div>
          <span className="font-medium">Roles:</span> {(auth.roles ?? []).join(', ') || '—'}
        </div>
      </div>
    </div>
  )
}

