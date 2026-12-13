import { afterEach, describe, expect, it, vi } from 'vitest'
import { cleanup, render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import { AuthProvider } from '../contexts/AuthContext'
import { ToastProvider } from '../contexts/ToastContext'
import EventDetailPage from './EventDetailPage'
import { bookEvent, getEvent } from '../api/events'
import type { EventItem } from '../types'
vi.mock('../api/events', () => ({ getEvent: vi.fn(), bookEvent: vi.fn() }))
const fixture: EventItem = { id: 8, eventCode: 'JAZZ', name: 'Late Night Jazz', description: 'Live set in an intimate room.', venue: 'Blue Room', category: 'Music', eventDate: '2027-02-10T20:00:00', ticketPrice: 600, totalSeats: 20, availableSeats: 4 }
function renderDetail() { return render(<MemoryRouter initialEntries={['/events/8']}><AuthProvider><ToastProvider><Routes><Route path="/events/:id" element={<EventDetailPage />} /></Routes></ToastProvider></AuthProvider></MemoryRouter>) }
afterEach(() => { cleanup(); localStorage.clear(); vi.clearAllMocks() })
describe('event booking controls', () => {
  it('lets an authenticated attendee choose ticket quantity and confirms the booking', async () => {
    localStorage.setItem('gather-token', 'test-token')
    localStorage.setItem('gather-user', JSON.stringify({ id: 1, fullName: 'Rae User', email: 'rae@example.com', role: 'USER' }))
    vi.mocked(getEvent).mockResolvedValue(fixture); vi.mocked(bookEvent).mockResolvedValue({})
    const user = userEvent.setup(); renderDetail()
    expect(await screen.findByRole('heading', { name: 'Late Night Jazz' })).toBeInTheDocument()
    await user.click(screen.getByRole('button', { name: 'Add one ticket' }))
    expect(screen.getByText('2')).toBeInTheDocument()
    await user.click(screen.getByRole('button', { name: 'Book tickets' }))
    expect(await screen.findByText('You’re on the list. See you there.')).toBeInTheDocument()
    expect(bookEvent).toHaveBeenCalledWith(8, 2)
  })
  it('disables booking when the event is sold out', async () => {
    vi.mocked(getEvent).mockResolvedValue({ ...fixture, availableSeats: 0 }); renderDetail()
    expect(await screen.findByRole('button', { name: /sold out/i })).toBeDisabled()
  })
})
