import { api } from './client'
import type { AdminBooking, AdminDashboard, EventItem, Page } from '../types'

export async function getAdminDashboard() {
  const { data } = await api.get<AdminDashboard>('/admin/dashboard')
  return data
}

export async function getAdminEvents(page = 0) {
  const { data } = await api.get<Page<EventItem>>('/admin/events', { params: { page, size: 20 } })
  return data
}

export async function getAdminBookings(page = 0) {
  const { data } = await api.get<Page<AdminBooking>>('/admin/bookings', { params: { page, size: 10 } })
  return data
}
