import { api } from './client'
import type { EventItem, EventPayload, Page } from '../types'
export type EventFilters = { name?: string; venue?: string; category?: string; fromDate?: string; toDate?: string; minPrice?: number; maxPrice?: number; page?: number; size?: number; sort?: string }
export async function getEvent(id: number) { const { data } = await api.get<EventItem>(`/events/${id}`); return data }
export async function getEvents(filters: EventFilters = {}) { const { data } = await api.get<Page<EventItem>>('/events/search', { params: { size: 12, sort: 'eventDate,asc', ...filters } }); return data }
export async function createEvent(payload: EventPayload) { const { data } = await api.post<EventItem>('/events', payload); return data }
export async function updateEvent(id: number, payload: EventPayload) { const { data } = await api.put<EventItem>(`/events/${id}`, payload); return data }
export async function deleteEvent(id: number) { await api.delete(`/events/${id}`) }
export async function addSeats(id: number, seats: number) { const { data } = await api.post<EventItem>(`/events/${id}/add-seats`, { seats }); return data }
export async function bookEvent(id: number, tickets: number) { const { data } = await api.post(`/events/${id}/book`, { tickets }); return data }
