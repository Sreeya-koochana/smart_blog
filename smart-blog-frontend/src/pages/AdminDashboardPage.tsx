import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../services/api'
import type { Blog, Page } from '../services/types'

export default function AdminDashboardPage() {
  const [data, setData] = useState<Page<Blog> | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    ;(async () => {
      setError(null)
      try {
        const res = await api.get<Page<Blog>>('/api/blogs', { params: { page: 0, size: 20, sort: 'mostViewed' } })
        setData(res.data)
      } catch (err: any) {
        setError(err?.response?.data?.message ?? 'Failed to load admin data')
      }
    })()
  }, [])

  return (
    <div className="space-y-4">
      <div className="rounded-xl border bg-white p-5">
        <h1 className="text-xl font-semibold">Admin dashboard</h1>
        <p className="mt-1 text-sm text-slate-600">Quick view of trending posts (most viewed).</p>
      </div>

      {error && <div className="rounded-md border border-red-200 bg-red-50 p-3 text-sm text-red-700">{error}</div>}

      <div className="rounded-xl border bg-white p-5">
        <h2 className="text-sm font-semibold text-slate-700">Trending</h2>
        <div className="mt-3 space-y-2">
          {data?.content?.map((b) => (
            <Link key={b.id} to={`/blogs/${b.id}`} className="flex items-center justify-between rounded-md border p-3">
              <div>
                <div className="font-medium">{b.title}</div>
                <div className="text-xs text-slate-600">
                  {b.views} views • {b.likeCount} likes • {b.commentCount} comments
                </div>
              </div>
              <div className="text-xs text-slate-600">{b.authorUsername}</div>
            </Link>
          ))}
          {!data?.content?.length && <div className="text-sm text-slate-600">No posts yet.</div>}
        </div>
      </div>
    </div>
  )
}

