export type AuthResponse = {
  accessToken: string
  tokenType: string
  username: string
  roles: string[]
}

export type Blog = {
  id: number
  title: string
  summary: string | null
  content: string
  authorUsername: string
  category: string | null
  tags: string[]
  views: number
  likeCount: number
  commentCount: number
  readingTimeMinutes: number
  createdAt: string
  updatedAt: string
}

export type Page<T> = {
  content: T[]
  totalElements: number
  totalPages: number
  number: number
  size: number
}

export type Comment = {
  id: number
  blogId: number
  username: string
  content: string
  createdAt: string
}

