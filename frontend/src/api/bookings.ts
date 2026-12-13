import { api } from './client'
import type { Booking, Page } from '../types'
export async function getMyBookings(page = 0) { const { data } = await api.get<Page<Booking>>('/bookings/me', { params: { page, size: 10, sort: 'bookingDate,desc' } }); return data }
export async function cancelBooking(id: number) { const { data } = await api.post<Booking>(`/bookings/${id}/cancel`); return data }
