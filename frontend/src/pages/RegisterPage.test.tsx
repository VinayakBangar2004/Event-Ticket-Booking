import { afterEach, describe, expect, it, vi } from 'vitest'
import { cleanup, render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { registerUser } from '../api/auth'
import type { AuthResponse } from '../types'
import RegisterPage from './RegisterPage'

const { accept } = vi.hoisted(() => ({ accept: vi.fn() }))
vi.mock('../api/auth', () => ({ registerUser: vi.fn(), loginUser: vi.fn() }))
vi.mock('../contexts/AuthContext', () => ({ useAuth: () => ({ accept }) }))

const response: AuthResponse = { token: 'test-token', tokenType: 'Bearer', user: { id: 5, fullName: 'Rae User', email: 'rae@example.com', role: 'USER' } }
function renderRegister() {
  return render(<MemoryRouter initialEntries={['/register']}><Routes>
    <Route path="/register" element={<RegisterPage />} />
    <Route path="/events" element={<h1>Event discovery</h1>} />
  </Routes></MemoryRouter>)
}
async function fillValidForm(user: ReturnType<typeof userEvent.setup>) {
  await user.type(screen.getByLabelText('Full name'), 'Rae User')
  await user.type(screen.getByLabelText('Email address'), 'rae@example.com')
  await user.type(screen.getByPlaceholderText('At least 10 characters'), 'SecurePass123!')
  await user.type(screen.getByLabelText('Confirm password'), 'SecurePass123!')
}

afterEach(() => { cleanup(); localStorage.clear(); vi.clearAllMocks() })

describe('registration form', () => {
  it('validates required fields before sending a request', async () => {
    const user = userEvent.setup(); renderRegister()
    await user.click(screen.getByRole('button', { name: /create my account/i }))
    await waitFor(() => expect(screen.getByText('Enter your full name')).toBeInTheDocument())
    expect(screen.getByText('Enter a valid email address')).toBeInTheDocument()
    expect(registerUser).not.toHaveBeenCalled()
  })

  it('accepts the returned session and navigates after successful registration', async () => {
    vi.mocked(registerUser).mockResolvedValue(response)
    const user = userEvent.setup(); renderRegister(); await fillValidForm(user)
    await user.click(screen.getByRole('button', { name: /create my account/i }))
    expect(await screen.findByRole('heading', { name: 'Event discovery' })).toBeInTheDocument()
    expect(registerUser).toHaveBeenCalledWith({ fullName: 'Rae User', email: 'rae@example.com', password: 'SecurePass123!' })
    expect(accept).toHaveBeenCalledWith(response)
  })

  it('shows backend registration errors in the form', async () => {
    vi.mocked(registerUser).mockRejectedValue(new Error('This email is already registered.'))
    const user = userEvent.setup(); renderRegister(); await fillValidForm(user)
    await user.click(screen.getByRole('button', { name: /create my account/i }))
    expect(await screen.findByRole('alert')).toHaveTextContent('This email is already registered.')
  })

  it('blocks registration when the password confirmation does not match', async () => {
    const user = userEvent.setup(); renderRegister()
    await user.type(screen.getByLabelText('Full name'), 'Rae User')
    await user.type(screen.getByLabelText('Email address'), 'rae@example.com')
    await user.type(screen.getByPlaceholderText('At least 10 characters'), 'SecurePass123!')
    await user.type(screen.getByLabelText('Confirm password'), 'DifferentPass123!')
    await user.click(screen.getByRole('button', { name: /create my account/i }))
    expect(await screen.findByText('Passwords must match')).toBeInTheDocument()
    expect(registerUser).not.toHaveBeenCalled()
  })
})
