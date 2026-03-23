import React, { createContext, useContext, useEffect, useMemo, useState } from 'react'
import { api } from '../services/api'
import type { AuthResponse } from '../services/types'

type AuthState = {
  username: string | null
  roles: string[]
  accessToken: string | null
}

type AuthContextValue = AuthState & {
  isAuthenticated: boolean
  login: (username: string, password: string) => Promise<void>
  register: (username: string, email: string, password: string) => Promise<void>
  logout: () => void
  hasRole: (role: string) => boolean
}

const AuthContext = createContext<AuthContextValue | null>(null)

function loadInitial(): AuthState {
  const accessToken = localStorage.getItem('accessToken')
  const username = localStorage.getItem('username')
  const rolesRaw = localStorage.getItem('roles')
  const roles = rolesRaw ? JSON.parse(rolesRaw) : []
  return { accessToken, username, roles }
}

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [state, setState] = useState<AuthState>(() => loadInitial())

  useEffect(() => {
    if (state.accessToken) localStorage.setItem('accessToken', state.accessToken)
    else localStorage.removeItem('accessToken')

    if (state.username) localStorage.setItem('username', state.username)
    else localStorage.removeItem('username')

    localStorage.setItem('roles', JSON.stringify(state.roles ?? []))
  }, [state])

  const value = useMemo<AuthContextValue>(() => {
    const isAuthenticated = Boolean(state.accessToken)
    const hasRole = (role: string) => state.roles.includes(role)

    return {
      ...state,
      isAuthenticated,
      hasRole,
      logout: () => setState({ accessToken: null, username: null, roles: [] }),
      register: async (username: string, email: string, password: string) => {
        await api.post('/api/auth/register', { username, email, password })
      },
      login: async (username: string, password: string) => {
        const res = await api.post<AuthResponse>('/api/auth/login', { username, password })
        setState({
          accessToken: res.data.accessToken,
          username: res.data.username,
          roles: res.data.roles ?? [],
        })
      },
    }
  }, [state])

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used within AuthProvider')
  return ctx
}

