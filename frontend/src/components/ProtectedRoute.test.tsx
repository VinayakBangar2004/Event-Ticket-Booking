import { afterEach, describe, expect, it } from 'vitest'
import { cleanup, render, screen } from '@testing-library/react'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import ProtectedRoute from './ProtectedRoute'
import { AuthProvider } from '../contexts/AuthContext'
function renderAdminRoute(role?: 'USER' | 'ADMIN') {
  localStorage.clear()
  if (role) { localStorage.setItem('gather-token', 'test'); localStorage.setItem('gather-user', JSON.stringify({ id: 1, fullName: 'Rae', email: 'rae@example.com', role })) }
  return render(<MemoryRouter initialEntries={['/admin']}><AuthProvider><Routes><Route element={<ProtectedRoute admin />}><Route path="/admin" element={<h1>Admin controls</h1>} /></Route><Route path="/" element={<h1>Home page</h1>} /><Route path="/login" element={<h1>Login page</h1>} /></Routes></AuthProvider></MemoryRouter>)
}
afterEach(() => { cleanup(); localStorage.clear() })
describe('admin route authorization', () => {
  it('shows admin controls only for administrators', () => { renderAdminRoute('ADMIN'); expect(screen.getByRole('heading', { name: 'Admin controls' })).toBeInTheDocument() })
  it('redirects a regular user away from the admin route', () => { renderAdminRoute('USER'); expect(screen.getByRole('heading', { name: 'Home page' })).toBeInTheDocument() })
  it('sends unauthenticated visitors to sign in', () => { renderAdminRoute(); expect(screen.getByRole('heading', { name: 'Login page' })).toBeInTheDocument() })
})
