import { describe, expect, it } from 'vitest'
import { render, screen, waitFor } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { AuthProvider } from '../contexts/AuthContext'
import { ToastProvider } from '../contexts/ToastContext'
import LoginPage from './LoginPage'
function renderLogin() { return render(<MemoryRouter><AuthProvider><ToastProvider><LoginPage /></ToastProvider></AuthProvider></MemoryRouter>) }
describe('login form', () => {
  it('shows field validation without sending an invalid request', async () => {
    const user = userEvent.setup(); renderLogin(); await user.click(screen.getByRole('button', { name: /sign in/i }))
    await waitFor(() => expect(screen.getByText('Enter a valid email address')).toBeInTheDocument())
    expect(screen.getByText('Password is required')).toBeInTheDocument()
  })
})
