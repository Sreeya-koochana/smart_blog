import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api } from '../services/api'

export default function CreateBlogPage() {
  const nav = useNavigate()
  const [title, setTitle] = useState('')
  const [category, setCategory] = useState('')
  const [tags, setTags] = useState('')
  const [content, setContent] = useState('')
  const [summary, setSummary] = useState('')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    // basic AI assist: keep summary filled if empty
    if (!summary && content.trim().length > 120) {
      api
        .post('/api/ai/summary', { prompt: content })
        .then((res) => setSummary(res.data?.suggestions?.[0] ?? ''))
        .catch(() => {})
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [content])

  return (
    <div className="mx-auto max-w-3xl space-y-4">
      <div className="rounded-xl border bg-white p-5">
        <h1 className="text-xl font-semibold">Create blog</h1>
        <p className="mt-1 text-sm text-slate-600">Write your post and use AI helpers for titles/tags/summary.</p>
      </div>

      {error && <div className="rounded-md border border-red-200 bg-red-50 p-3 text-sm text-red-700">{error}</div>}

      <div className="rounded-xl border bg-white p-5 space-y-4">
        <div>
          <label className="text-sm font-medium">Title</label>
          <div className="mt-1 flex gap-2">
            <input
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              className="flex-1 rounded-md border border-slate-200 px-3 py-2"
              placeholder="Your blog title"
            />
            <button
              type="button"
              onClick={async () => {
                const res = await api.post('/api/ai/titles', { prompt: title || content || 'Blog topic' })
                const s = res.data?.suggestions?.[0]
                if (s) setTitle(s)
              }}
              className="rounded-md border border-slate-200 bg-white px-3 py-2 text-sm hover:bg-slate-50"
            >
              AI title
            </button>
          </div>
        </div>

        <div className="grid gap-4 md:grid-cols-2">
          <div>
            <label className="text-sm font-medium">Category</label>
            <input
              value={category}
              onChange={(e) => setCategory(e.target.value)}
              className="mt-1 w-full rounded-md border border-slate-200 px-3 py-2"
              placeholder="e.g. backend"
            />
          </div>
          <div>
            <label className="text-sm font-medium">Tags</label>
            <div className="mt-1 flex gap-2">
              <input
                value={tags}
                onChange={(e) => setTags(e.target.value)}
                className="flex-1 rounded-md border border-slate-200 px-3 py-2"
                placeholder="comma separated (e.g. spring, jwt)"
              />
              <button
                type="button"
                onClick={async () => {
                  const res = await api.post('/api/ai/tags', { prompt: content || title })
                  const s = (res.data?.suggestions ?? []).join(', ')
                  if (s) setTags(s)
                }}
                className="rounded-md border border-slate-200 bg-white px-3 py-2 text-sm hover:bg-slate-50"
              >
                AI tags
              </button>
            </div>
          </div>
        </div>

        <div>
          <label className="text-sm font-medium">Summary</label>
          <div className="mt-1 flex gap-2">
            <textarea
              value={summary}
              onChange={(e) => setSummary(e.target.value)}
              className="min-h-[84px] flex-1 rounded-md border border-slate-200 px-3 py-2"
              placeholder="Optional (AI can generate)"
            />
            <button
              type="button"
              onClick={async () => {
                const res = await api.post('/api/ai/summary', { prompt: content || title })
                const s = res.data?.suggestions?.[0]
                if (s) setSummary(s)
              }}
              className="h-fit rounded-md border border-slate-200 bg-white px-3 py-2 text-sm hover:bg-slate-50"
            >
              AI summary
            </button>
          </div>
        </div>

        <div>
          <label className="text-sm font-medium">Content</label>
          <textarea
            value={content}
            onChange={(e) => setContent(e.target.value)}
            className="mt-1 min-h-[260px] w-full rounded-md border border-slate-200 px-3 py-2"
            placeholder="Write your blog content..."
          />
          <div className="mt-2">
            <button
              type="button"
              onClick={async () => {
                const res = await api.post('/api/ai/suggest', { prompt: content || title })
                alert((res.data?.suggestions ?? []).join('\n\n'))
              }}
              className="rounded-md border border-slate-200 bg-white px-3 py-2 text-sm hover:bg-slate-50"
            >
              AI writing suggestions
            </button>
          </div>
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
              const res = await api.post('/api/blogs', {
                title,
                content,
                summary: summary || undefined,
                category: category || undefined,
                tags: tagSet.length ? tagSet : undefined,
              })
              nav(`/blogs/${res.data.id}`)
            } catch (err: any) {
              setError(err?.response?.data?.message ?? 'Failed to create blog')
            } finally {
              setBusy(false)
            }
          }}
          className="w-full rounded-md bg-slate-900 px-3 py-2 font-medium text-white disabled:opacity-60"
        >
          {busy ? 'Creating...' : 'Create blog'}
        </button>
      </div>
    </div>
  )
}

