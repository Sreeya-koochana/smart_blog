import { useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../services/api'
import type { Blog, Page } from '../services/types'

export default function HomePage() {
  const [q, setQ] = useState('')
  const [category, setCategory] = useState('')
  const [tag, setTag] = useState('')
  const [sort, setSort] = useState<'latest' | 'mostLiked' | 'mostViewed'>('latest')
  const [page, setPage] = useState(0)
  const [data, setData] = useState<Page<Blog> | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)

  const params = useMemo(() => {
    const p: any = { page, size: 10, sort }
    if (q.trim()) p.q = q.trim()
    if (category.trim()) p.category = category.trim()
    if (tag.trim()) p.tag = tag.trim()
    return p
  }, [q, category, tag, page, sort])

  useEffect(() => {
    ;(async () => {
      setBusy(true)
      setError(null)
      try {
        const res = await api.get<Page<Blog>>('/api/blogs', { params })
        setData(res.data)
      } catch (err: any) {
        setError(err?.response?.data?.message ?? 'Failed to load blogs')
      } finally {
        setBusy(false)
      }
    })()
  }, [params])

  return (
    <div className="space-y-4">
      <div className="rounded-xl border bg-white p-4">
        <div className="flex flex-col gap-3 md:flex-row md:items-end">
          <div className="flex-1">
            <label className="text-sm font-medium">Search title</label>
            <input
              value={q}
              onChange={(e) => {
                setPage(0)
                setQ(e.target.value)
              }}
              className="mt-1 w-full rounded-md border border-slate-200 px-3 py-2"
              placeholder="e.g. Spring Security"
            />
          </div>
          <div className="w-full md:w-56">
            <label className="text-sm font-medium">Category</label>
            <input
              value={category}
              onChange={(e) => {
                setPage(0)
                setCategory(e.target.value)
              }}
              className="mt-1 w-full rounded-md border border-slate-200 px-3 py-2"
              placeholder="e.g. backend"
            />
          </div>
          <div className="w-full md:w-56">
            <label className="text-sm font-medium">Tag</label>
            <input
              value={tag}
              onChange={(e) => {
                setPage(0)
                setTag(e.target.value)
              }}
              className="mt-1 w-full rounded-md border border-slate-200 px-3 py-2"
              placeholder="e.g. ai"
            />
          </div>
          <div className="w-full md:w-56">
            <label className="text-sm font-medium">Sort</label>
            <select
              value={sort}
              onChange={(e) => {
                setPage(0)
                setSort(e.target.value as any)
              }}
              className="mt-1 w-full rounded-md border border-slate-200 px-3 py-2"
            >
              <option value="latest">Latest</option>
              <option value="mostLiked">Most liked</option>
              <option value="mostViewed">Most viewed</option>
            </select>
          </div>
        </div>
      </div>

      {error && <div className="rounded-md border border-red-200 bg-red-50 p-3 text-sm text-red-700">{error}</div>}
      {busy && <div className="text-sm text-slate-600">Loading...</div>}

      <div className="grid gap-4">
        {data?.content?.map((b) => (
          <Link key={b.id} to={`/blogs/${b.id}`} className="rounded-xl border bg-white p-4 hover:bg-slate-50">
            <div className="flex items-start justify-between gap-4">
              <div>
                <h2 className="text-lg font-semibold">{b.title}</h2>
                <div className="mt-1 text-sm text-slate-600">
                  by {b.authorUsername}
                  {b.category ? ` • ${b.category}` : ''} • {b.readingTimeMinutes} min read
                </div>
              </div>
              <div className="text-right text-xs text-slate-600">
                <div>{b.views} views</div>
                <div>{b.likeCount} likes</div>
              </div>
            </div>
            {b.summary && <p className="mt-3 line-clamp-3 text-sm text-slate-700">{b.summary}</p>}
            {b.tags?.length > 0 && (
              <div className="mt-3 flex flex-wrap gap-2">
                {b.tags.slice(0, 6).map((t) => (
                  <span key={t} className="rounded-full bg-slate-100 px-2.5 py-1 text-xs text-slate-700">
                    #{t}
                  </span>
                ))}
              </div>
            )}
          </Link>
        ))}
      </div>

      {data && (
        <div className="flex items-center justify-between">
          <button
            disabled={data.number <= 0}
            onClick={() => setPage((p) => Math.max(0, p - 1))}
            className="rounded-md border border-slate-200 bg-white px-3 py-2 text-sm disabled:opacity-60"
          >
            Prev
          </button>
          <div className="text-sm text-slate-600">
            Page {data.number + 1} / {Math.max(1, data.totalPages)}
          </div>
          <button
            disabled={data.number + 1 >= data.totalPages}
            onClick={() => setPage((p) => p + 1)}
            className="rounded-md border border-slate-200 bg-white px-3 py-2 text-sm disabled:opacity-60"
          >
            Next
          </button>
        </div>
      )}
    </div>
  )
}

