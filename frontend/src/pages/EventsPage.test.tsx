import { afterEach, describe, expect, it, vi } from 'vitest'
import { cleanup, fireEvent, render, screen, waitFor } from '@testing-library/react'
import { MemoryRouter, Route, Routes } from 'react-router-dom'
import EventsPage from './EventsPage'
import type { EventItem, Page } from '../types'
import { getEvents } from '../api/events'
vi.mock('../api/events', () => ({ getEvents: vi.fn() }))
const fixture: EventItem = { id: 2, eventCode: 'JAZZ', name: 'Late Night Jazz', description: 'Live set', venue: 'Blue Room', category: 'Music', eventDate: '2027-02-10T20:00:00', ticketPrice: 600, totalSeats: 40, availableSeats: 32 }
const result: Page<EventItem> = { content: [fixture], totalElements: 1, totalPages: 1, number: 0, size: 12, first: true, last: true }
afterEach(() => { cleanup(); vi.clearAllMocks() })
describe('event discovery', () => {
  it('loads and displays matching events from the API', async () => {
    vi.mocked(getEvents).mockResolvedValue(result)
    render(<MemoryRouter initialEntries={['/events?category=Music']}><Routes><Route path="/events" element={<EventsPage />} /></Routes></MemoryRouter>)
    expect(await screen.findByRole('link', { name: 'View Late Night Jazz' })).toBeInTheDocument()
    await waitFor(() => expect(getEvents).toHaveBeenCalledWith(expect.objectContaining({ category: 'Music' })))
  })
  it('allows the user to filter events by venue', async () => {
    vi.mocked(getEvents).mockResolvedValue(result)
    render(<MemoryRouter initialEntries={['/events']}><Routes><Route path="/events" element={<EventsPage />} /></Routes></MemoryRouter>)
    await screen.findByRole('link', { name: 'View Late Night Jazz' })
    fireEvent.change(screen.getByRole('textbox', { name: 'Venue' }), { target: { value: 'Blue Room' } })
    await waitFor(() => expect(getEvents).toHaveBeenLastCalledWith(expect.objectContaining({ venue: 'Blue Room' })))
  })
  it('allows the user to change event sorting', async () => {
    vi.mocked(getEvents).mockResolvedValue(result)
    render(<MemoryRouter initialEntries={['/events']}><Routes><Route path="/events" element={<EventsPage />} /></Routes></MemoryRouter>)
    await screen.findByRole('link', { name: 'View Late Night Jazz' })
    fireEvent.change(screen.getByRole('combobox', { name: 'Sort events' }), { target: { value: 'ticketPrice,desc' } })
    await waitFor(() => expect(getEvents).toHaveBeenLastCalledWith(expect.objectContaining({ sort: 'ticketPrice,desc', page: 0 })))
  })
})
