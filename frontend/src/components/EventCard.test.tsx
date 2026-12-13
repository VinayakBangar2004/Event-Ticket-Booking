import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { describe, expect, it } from 'vitest'
import EventCard from './EventCard'
import type { EventItem } from '../types'
const event: EventItem = { id: 8, eventCode: 'SOLD-OUT', name: 'Night Market', description: 'Food and friends', venue: 'Old Mill', category: 'Food', eventDate: '2027-01-10T19:30:00', ticketPrice: 450, totalSeats: 10, availableSeats: 0 }
describe('EventCard', () => {
  it('shows an accessible event link, price, and sold-out inventory state', () => {
    render(<MemoryRouter><EventCard event={event} /></MemoryRouter>)
    expect(screen.getByRole('link', { name: 'View Night Market' })).toHaveAttribute('href', '/events/8')
    expect(screen.getByText('Sold out')).toBeInTheDocument()
    expect(screen.getByText(/₹450/)).toBeInTheDocument()
  })
})
