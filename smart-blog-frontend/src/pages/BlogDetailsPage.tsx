import { useEffect, useMemo, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { api } from '../services/api'
import type { Blog, Comment, Page } from '../services/types'
import { useAuth } from '../state/auth'

export default function BlogDetailsPage() {
  const { id } = useParams()
  const blogId = Number(id)
  const auth = useAuth()
  const nav = useNavigate()

  const [blog, setBlog] = useState<Blog | null>(null)
  const [comments, setComments] = useState<Page<Comment> | null>(null)
  const [commentText, setCommentText] = useState('')
  const [error, setError] = useState<string | null>(null)

  const canEdit = useMemo(() => {
    if (!blog || !auth.isAuthenticated) return false
    return auth.hasRole('ROLE_ADMIN') || blog.authorUsername === auth.username
  }, [blog, auth])

  async function load() {
    setError(null)
    try {
      const b = await api.get<Blog>(`/api/blogs/${blogId}`)
      setBlog(b.data)
      const c = await api.get<Page<Comment>>(`/api/blogs/${blogId}/comments`, { params: { page: 0, size: 10 } })
      setComments(c.data)
    } catch (err: any) {
      setError(err?.response?.data?.message ?? 'Failed to load blog')
    }
  }

  useEffect(() => {
    if (!Number.isFinite(blogId)) return
    load()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [blogId])

  if (!Number.isFinite(blogId)) return <div>Invalid blog id</div>

  return (
    <div className="space-y-4">
      {error && <div className="rounded-md border border-red-200 bg-red-50 p-3 text-sm text-red-700">{error}</div>}

      {blog && (
        <div className="rounded-xl border bg-white p-5">
          <div className="flex items-start justify-between gap-4">
            <div>
              <h1 className="text-2xl font-semibold leading-tight">{blog.title}</h1>
              <div className="mt-2 text-sm text-slate-600">
                by {blog.authorUsername}
                {blog.category ? ` • ${blog.category}` : ''} • {blog.readingTimeMinutes} min read • {blog.views} views
              </div>
              {blog.tags?.length > 0 && (
                <div className="mt-3 flex flex-wrap gap-2">
                  {blog.tags.map((t) => (
                    <span key={t} className="rounded-full bg-slate-100 px-2.5 py-1 text-xs text-slate-700">
                      #{t}
                    </span>
                  ))}
                </div>
              )}
            </div>
            <div className="flex flex-col gap-2">
              {canEdit && (
                <Link
                  to={`/blogs/${blog.id}/edit`}
                  className="rounded-md border border-slate-200 bg-white px-3 py-2 text-sm hover:bg-slate-50"
                >
                  Edit
                </Link>
              )}
              <button
                onClick={async () => {
                  if (!auth.isAuthenticated) return nav('/login')
                  await api.post(`/api/blogs/${blogId}/like`)
                  await load()
                }}
                className="rounded-md bg-slate-900 px-3 py-2 text-sm font-medium text-white"
              >
                Like ({blog.likeCount})
              </button>
            </div>
          </div>

          {blog.summary && <p className="mt-5 text-sm text-slate-700">{blog.summary}</p>}
          <div className="prose prose-slate mt-6 max-w-none whitespace-pre-wrap">{blog.content}</div>
        </div>
      )}

      <div className="rounded-xl border bg-white p-5">
        <div className="flex items-center justify-between">
          <h2 className="text-lg font-semibold">Comments</h2>
          <div className="text-sm text-slate-600">{blog?.commentCount ?? 0} total</div>
        </div>

        {auth.isAuthenticated ? (
          <form
            className="mt-4 flex gap-2"
            onSubmit={async (e) => {
              e.preventDefault()
              if (!commentText.trim()) return
              await api.post(`/api/blogs/${blogId}/comments`, { content: commentText })
              setCommentText('')
              await load()
            }}
          >
            <input
              value={commentText}
              onChange={(e) => setCommentText(e.target.value)}
              className="flex-1 rounded-md border border-slate-200 px-3 py-2"
              placeholder="Write a comment..."
            />
            <button className="rounded-md bg-slate-900 px-3 py-2 text-sm font-medium text-white">Post</button>
          </form>
        ) : (
          <div className="mt-4 text-sm text-slate-600">
            <Link to="/login" className="underline">
              Login
            </Link>{' '}
            to comment.
          </div>
        )}

        <div className="mt-4 space-y-3">
          {comments?.content?.map((c) => (
            <div key={c.id} className="rounded-md border border-slate-200 p-3">
              <div className="text-xs text-slate-600">{c.username}</div>
              <div className="mt-1 whitespace-pre-wrap text-sm text-slate-800">{c.content}</div>
            </div>
          ))}
          {!comments?.content?.length && <div className="text-sm text-slate-600">No comments yet.</div>}
        </div>
      </div>
    </div>
  )
}

