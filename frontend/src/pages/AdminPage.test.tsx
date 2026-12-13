import { afterEach, describe, expect, it, vi } from 'vitest'
import { cleanup, fireEvent, render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router-dom'
import { ToastProvider } from '../contexts/ToastContext'
import { addSeats, createEvent, deleteEvent, updateEvent } from '../api/events'
import { getAdminBookings, getAdminDashboard, getAdminEvents } from '../api/admin'
import type { AdminBooking, AdminDashboard, EventItem, Page } from '../types'
import AdminPage from './AdminPage'

vi.mock('../api/events', () => ({ createEvent: vi.fn(), updateEvent: vi.fn(), deleteEvent: vi.fn(), addSeats: vi.fn() }))
vi.mock('../api/admin', () => ({ getAdminEvents: vi.fn(), getAdminBookings: vi.fn(), getAdminDashboard: vi.fn() }))
const fixture: EventItem = { id: 7, eventCode: 'FRIDAY-JAZZ', name: 'Friday Jazz', description: 'Live music', venue: 'Blue Room', category: 'Music', eventDate: '2027-03-19T20:00:00', ticketPrice: 650, totalSeats: 40, availableSeats: 32 }
const page: Page<EventItem> = { content: [fixture], totalElements: 1, totalPages: 1, number: 0, size: 20, first: true, last: true }
const summary: AdminDashboard = { totalEvents: 4, totalBookings: 12, confirmedBookings: 10, cancelledBookings: 2, ticketsSold: 23, availableTickets: 140, confirmedRevenue: 14950 }
const recentBooking: AdminBooking = { id: 9, bookingReference: 'EB-RECENT-9', eventId: 7, eventName: 'Friday Jazz', venue: 'Blue Room', eventDate: '2027-03-19T20:00:00', tickets: 2, ticketPriceAtBooking: 650, totalPrice: 1300, bookingDate: '2026-12-01T12:00:00', status: 'CONFIRMED', attendeeName: 'Rae User', attendeeEmail: 'rae@example.com' }
const bookingPage: Page<AdminBooking> = { content: [recentBooking], totalElements: 12, totalPages: 2, number: 0, size: 10, first: true, last: false }
function renderAdmin() { return render(<MemoryRouter><ToastProvider><AdminPage /></ToastProvider></MemoryRouter>) }
afterEach(() => { cleanup(); vi.clearAllMocks() })

describe('admin event controls', () => {
  it('publishes a valid event from the admin form', async () => {
    vi.mocked(getAdminEvents).mockResolvedValue({ ...page, content: [] })
    vi.mocked(getAdminDashboard).mockResolvedValue(summary)
    vi.mocked(getAdminBookings).mockResolvedValue({ ...bookingPage, content: [] })
    vi.mocked(createEvent).mockResolvedValue(fixture)
    const user = userEvent.setup(); renderAdmin()
    await user.type(screen.getByLabelText('Event code'), 'FRIDAY-JAZZ')
    await user.type(screen.getByLabelText('Event name'), 'Friday Jazz')
    await user.type(screen.getByLabelText('Description'), 'Live music in the Blue Room')
    await user.type(screen.getByLabelText('Venue'), 'Blue Room')
    fireEvent.change(screen.getByLabelText('Event date & time'), { target: { value: '2027-03-19T20:00' } })
    await user.type(screen.getByLabelText('Price per ticket (₹)'), '650')
    await user.clear(screen.getByLabelText('Capacity'))
    await user.type(screen.getByLabelText('Capacity'), '40')
    await user.click(screen.getByRole('button', { name: /publish event/i }))
    expect(createEvent).toHaveBeenCalledWith(expect.objectContaining({ eventCode: 'FRIDAY-JAZZ', name: 'Friday Jazz', totalSeats: 40 }))
    expect(await screen.findByText('Your event is live.')).toBeInTheDocument()
  })

  it('surfaces seat update failures as an actionable notification', async () => {
    vi.mocked(getAdminEvents).mockResolvedValue(page)
    vi.mocked(getAdminDashboard).mockResolvedValue(summary)
    vi.mocked(getAdminBookings).mockResolvedValue(bookingPage)
    vi.mocked(addSeats).mockRejectedValue(new Error('The event has reached its seat limit.'))
    const user = userEvent.setup(); renderAdmin()
    await screen.findByRole('heading', { name: 'Friday Jazz' })
    await user.type(screen.getByRole('spinbutton', { name: 'Seats to add for Friday Jazz' }), '3')
    await user.click(screen.getByRole('button', { name: 'Add seats to Friday Jazz' }))
    expect(await screen.findByText('The event has reached its seat limit.')).toBeInTheDocument()
    expect(addSeats).toHaveBeenCalledWith(7, 3)
  })

  it('shows booking metrics and attendee information from the admin APIs', async () => {
    vi.mocked(getAdminEvents).mockResolvedValue(page)
    vi.mocked(getAdminDashboard).mockResolvedValue(summary)
    vi.mocked(getAdminBookings).mockResolvedValue(bookingPage)
    renderAdmin()
    const overview = await screen.findByLabelText('Booking statistics')
    expect(overview).toHaveTextContent('Total events4')
    expect(overview).toHaveTextContent('Total bookings12')
    expect(overview).toHaveTextContent('Available tickets140')
    expect(overview).toHaveTextContent('Confirmed bookings 10')
    const table = await screen.findByRole('table', { name: 'Recent bookings' })
    expect(table).toHaveTextContent('EB-RECENT-9')
    expect(table).toHaveTextContent('Rae User')
    expect(table).toHaveTextContent('rae@example.com')
  })

  it('paginates the complete event management table', async () => {
    const nextEvent = { ...fixture, id: 8, eventCode: 'SECOND-EVENT', name: 'Second Event' }
    vi.mocked(getAdminEvents)
      .mockResolvedValueOnce({ ...page, totalElements: 2, totalPages: 2 })
      .mockResolvedValueOnce({ ...page, content: [nextEvent], totalElements: 2, totalPages: 2, number: 1, first: false, last: true })
    vi.mocked(getAdminDashboard).mockResolvedValue(summary)
    vi.mocked(getAdminBookings).mockResolvedValue({ ...bookingPage, content: [] })
    const user = userEvent.setup(); renderAdmin()
    await screen.findByRole('heading', { name: 'Friday Jazz' })
    await user.click(screen.getByRole('button', { name: 'Next events' }))
    expect(await screen.findByRole('heading', { name: 'Second Event' })).toBeInTheDocument()
    expect(getAdminEvents).toHaveBeenLastCalledWith(1)
  })

  it('paginates attendee booking information', async () => {
    const secondBooking = { ...recentBooking, id: 10, bookingReference: 'EB-RECENT-10', attendeeName: 'Nia Guest', attendeeEmail: 'nia@example.com' }
    vi.mocked(getAdminEvents).mockResolvedValue(page)
    vi.mocked(getAdminDashboard).mockResolvedValue(summary)
    vi.mocked(getAdminBookings)
      .mockResolvedValueOnce(bookingPage)
      .mockResolvedValueOnce({ ...bookingPage, content: [secondBooking], number: 1, first: false, last: true })
    const user = userEvent.setup(); renderAdmin()
    await screen.findByText('rae@example.com')
    await user.click(screen.getByRole('button', { name: 'Next bookings' }))
    expect(await screen.findByText('nia@example.com')).toBeInTheDocument()
    expect(getAdminBookings).toHaveBeenLastCalledWith(1)
  })

  it('loads an event into the form and saves admin edits', async () => {
    vi.spyOn(window, 'scrollTo').mockImplementation(() => {})
    vi.mocked(getAdminEvents).mockResolvedValue(page)
    vi.mocked(getAdminDashboard).mockResolvedValue(summary)
    vi.mocked(getAdminBookings).mockResolvedValue({ ...bookingPage, content: [] })
    vi.mocked(updateEvent).mockResolvedValue({ ...fixture, name: 'Updated Jazz' })
    const user = userEvent.setup(); renderAdmin()
    await screen.findByRole('heading', { name: 'Friday Jazz' })
    await user.click(screen.getByRole('button', { name: 'Edit Friday Jazz' }))
    const name = screen.getByLabelText('Event name')
    expect(name).toHaveValue('Friday Jazz')
    await user.clear(name)
    await user.type(name, 'Updated Jazz')
    await user.click(screen.getByRole('button', { name: /save changes/i }))
    expect(updateEvent).toHaveBeenCalledWith(7, expect.objectContaining({ name: 'Updated Jazz', totalSeats: 40 }))
    expect(await screen.findByText('Event details updated.')).toBeInTheDocument()
  })

  it('requires confirmation before deleting an event', async () => {
    vi.mocked(getAdminEvents).mockResolvedValue(page)
    vi.mocked(getAdminDashboard).mockResolvedValue(summary)
    vi.mocked(getAdminBookings).mockResolvedValue({ ...bookingPage, content: [] })
    vi.mocked(deleteEvent).mockResolvedValue(undefined)
    const user = userEvent.setup(); renderAdmin()
    await screen.findByRole('heading', { name: 'Friday Jazz' })
    await user.click(screen.getByRole('button', { name: 'Delete Friday Jazz' }))
    expect(screen.getByRole('dialog')).toHaveTextContent('Events with booking history are protected')
    await user.click(screen.getByRole('button', { name: 'Remove event' }))
    expect(deleteEvent).toHaveBeenCalledWith(7)
    expect(await screen.findByText('Event removed.')).toBeInTheDocument()
  })

  it('adds seats and confirms the inventory change', async () => {
    vi.mocked(getAdminEvents).mockResolvedValue(page)
    vi.mocked(getAdminDashboard).mockResolvedValue(summary)
    vi.mocked(getAdminBookings).mockResolvedValue({ ...bookingPage, content: [] })
    vi.mocked(addSeats).mockResolvedValue({ ...fixture, totalSeats: 44, availableSeats: 36 })
    const user = userEvent.setup(); renderAdmin()
    await screen.findByRole('heading', { name: 'Friday Jazz' })
    await user.type(screen.getByRole('spinbutton', { name: 'Seats to add for Friday Jazz' }), '4')
    await user.click(screen.getByRole('button', { name: 'Add seats to Friday Jazz' }))
    expect(addSeats).toHaveBeenCalledWith(7, 4)
    expect(await screen.findByText('4 seats added.')).toBeInTheDocument()
  })

  it('shows empty states when no events or bookings exist', async () => {
    vi.mocked(getAdminEvents).mockResolvedValue({ ...page, content: [], totalElements: 0, totalPages: 0 })
    vi.mocked(getAdminDashboard).mockResolvedValue({ ...summary, totalEvents: 0, totalBookings: 0 })
    vi.mocked(getAdminBookings).mockResolvedValue({ ...bookingPage, content: [], totalElements: 0, totalPages: 0 })
    renderAdmin()
    expect(await screen.findByText('Your calendar is open.')).toBeInTheDocument()
    expect(screen.getByText('No bookings yet.')).toBeInTheDocument()
  })
})
