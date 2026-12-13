import { afterEach, describe, expect, it, vi } from 'vitest'
import { cleanup, render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { AuthProvider } from '../contexts/AuthContext'
import { ToastProvider } from '../contexts/ToastContext'
import { cancelBooking, getMyBookings } from '../api/bookings'
import type { Booking, Page } from '../types'
import BookingsPage from './BookingsPage'
vi.mock('../api/bookings', () => ({ getMyBookings: vi.fn(), cancelBooking: vi.fn() }))
const booking: Booking = { id: 3, bookingReference: 'EB-BOOK-3', eventId: 9, eventName: 'Friday Jazz', venue: 'Blue Room', eventDate: '2027-03-19T20:00:00', tickets: 2, ticketPriceAtBooking: 600, totalPrice: 1200, bookingDate: '2026-12-01T12:00:00', status: 'CONFIRMED' }
const page: Page<Booking> = { content: [booking], totalElements: 1, totalPages: 1, number: 0, size: 10, first: true, last: true }
afterEach(() => { cleanup(); vi.clearAllMocks() })
describe('my bookings', () => {
  it('shows the cancellation confirmation and updates the booking after success', async () => {
    vi.mocked(getMyBookings).mockResolvedValue(page); vi.mocked(cancelBooking).mockResolvedValue({ ...booking, status: 'CANCELLED' })
    const user = userEvent.setup(); render(<MemoryRouter><AuthProvider><ToastProvider><BookingsPage /></ToastProvider></AuthProvider></MemoryRouter>)
    expect(await screen.findByRole('heading', { name: 'Friday Jazz' })).toBeInTheDocument()
    await user.click(screen.getByRole('button', { name: 'Cancel booking' }))
    expect(screen.getByRole('dialog')).toHaveTextContent('will be released back into the event inventory')
    await user.click(screen.getByRole('button', { name: 'Yes, cancel it' }))
    expect(await screen.findByText('Cancelled')).toBeInTheDocument()
    expect(cancelBooking).toHaveBeenCalledWith(3)
  })
})
