export type Role = 'USER' | 'ADMIN'
export type User = { id: number; fullName: string; email: string; role: Role }
export type AuthResponse = { token: string; tokenType: string; user: User }
export type EventItem = {
  id: number; eventCode: string; name: string; description: string; venue: string; category: string
  eventDate: string; ticketPrice: number; totalSeats: number; availableSeats: number; imageUrl?: string | null
}
export type Booking = {
  id: number; bookingReference: string; eventId: number; eventName: string; venue: string; eventDate: string
  tickets: number; ticketPriceAtBooking: number; totalPrice: number; bookingDate: string; status: 'CONFIRMED' | 'CANCELLED'
}
export type AdminDashboard = {
  totalEvents: number
  totalBookings: number
  confirmedBookings: number
  cancelledBookings: number
  ticketsSold: number
  availableTickets: number
  confirmedRevenue: number
}
export type AdminBooking = Booking & { attendeeName: string; attendeeEmail: string }
export type Page<T> = { content: T[]; totalElements: number; totalPages: number; number: number; size: number; first: boolean; last: boolean }
export type EventPayload = Omit<EventItem, 'id' | 'availableSeats' | 'totalSeats'> & { totalSeats: number }
