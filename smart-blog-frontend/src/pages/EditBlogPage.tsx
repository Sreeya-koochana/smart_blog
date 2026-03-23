import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { api } from '../services/api'
import type { Blog } from '../services/types'

export default function EditBlogPage() {
  const { id } = useParams()
  const blogId = Number(id)
  const nav = useNavigate()

  const [blog, setBlog] = useState<Blog | null>(null)
  const [title, setTitle] = useState('')
  const [category, setCategory] = useState('')
  const [tags, setTags] = useState('')
  const [content, setContent] = useState('')
  const [summary, setSummary] = useState('')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    ;(async () => {
      setError(null)
      try {
        const res = await api.get<Blog>(`/api/blogs/${blogId}`)
        setBlog(res.data)
        setTitle(res.data.title ?? '')
        setCategory(res.data.category ?? '')
        setTags((res.data.tags ?? []).join(', '))
        setContent(res.data.content ?? '')
        setSummary(res.data.summary ?? '')
      } catch (err: any) {
        setError(err?.response?.data?.message ?? 'Failed to load blog')
      }
    })()
  }, [blogId])

  if (!Number.isFinite(blogId)) return <div>Invalid blog id</div>

  return (
    <div className="mx-auto max-w-3xl space-y-4">
      <div className="rounded-xl border bg-white p-5">
        <h1 className="text-xl font-semibold">Edit blog</h1>
        <p className="mt-1 text-sm text-slate-600">Update your post.</p>
      </div>

      {error && <div className="rounded-md border border-red-200 bg-red-50 p-3 text-sm text-red-700">{error}</div>}

      {blog && (
        <div className="rounded-xl border bg-white p-5 space-y-4">
          <div>
            <label className="text-sm font-medium">Title</label>
            <input
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              className="mt-1 w-full rounded-md border border-slate-200 px-3 py-2"
            />
          </div>
          <div className="grid gap-4 md:grid-cols-2">
            <div>
              <label className="text-sm font-medium">Category</label>
              <input
                value={category}
                onChange={(e) => setCategory(e.target.value)}
                className="mt-1 w-full rounded-md border border-slate-200 px-3 py-2"
              />
            </div>
            <div>
              <label className="text-sm font-medium">Tags</label>
              <input
                value={tags}
                onChange={(e) => setTags(e.target.value)}
                className="mt-1 w-full rounded-md border border-slate-200 px-3 py-2"
              />
            </div>
          </div>
          <div>
            <label className="text-sm font-medium">Summary</label>
            <textarea
              value={summary}
              onChange={(e) => setSummary(e.target.value)}
              className="mt-1 min-h-[84px] w-full rounded-md border border-slate-200 px-3 py-2"
            />
          </div>
          <div>
            <label className="text-sm font-medium">Content</label>
            <textarea
              value={content}
              onChange={(e) => setContent(e.target.value)}
              className="mt-1 min-h-[260px] w-full rounded-md border border-slate-200 px-3 py-2"
            />
          </div>

          <button
            disabled={busy}
            onClick={async () => {
              setBusy(true)
              setError(null)
              try {
                const tagSet = tags
                  .split(',')
                  .map((t) => t.trim())
                  .filter(Boolean)
                await api.put(`/api/blogs/${blogId}`, {
                  title,
                  content,
                  summary: summary || '',
                  category,
                  tags: tagSet,
                })
                nav(`/blogs/${blogId}`)
              } catch (err: any) {
                setError(err?.response?.data?.message ?? 'Failed to update blog')
              } finally {
                setBusy(false)
              }
            }}
            className="w-full rounded-md bg-slate-900 px-3 py-2 font-medium text-white disabled:opacity-60"
          >
            {busy ? 'Saving...' : 'Save changes'}
          </button>
        </div>
      )}
    </div>
  )
}

