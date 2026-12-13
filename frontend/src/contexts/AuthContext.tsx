import { createContext, useContext, useMemo, useState, type ReactNode } from 'react'
import type { AuthResponse, User } from '../types'
type AuthState = { user: User | null; accept: (data: AuthResponse) => void; logout: () => void }
const AuthContext = createContext<AuthState | null>(null)
function readUser(): User | null { try { const raw = localStorage.getItem('gather-user'); return raw ? JSON.parse(raw) as User : null } catch { return null } }
export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(readUser)
  const value = useMemo<AuthState>(() => ({ user, accept: (data) => { localStorage.setItem('gather-token', data.token); localStorage.setItem('gather-user', JSON.stringify(data.user)); setUser(data.user) }, logout: () => { localStorage.removeItem('gather-token'); localStorage.removeItem('gather-user'); setUser(null) } }), [user])
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
export function useAuth() { const value = useContext(AuthContext); if (!value) throw new Error('useAuth must be used within AuthProvider'); return value }
