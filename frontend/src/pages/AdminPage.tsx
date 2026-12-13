import { useCallback, useEffect, useState, type FormEvent } from 'react'
import { ArrowUpRight, CalendarDays, Check, Edit3, Plus, Trash2, Users } from 'lucide-react'
import { addSeats, createEvent, deleteEvent, updateEvent } from '../api/events'
import { getAdminBookings, getAdminDashboard, getAdminEvents } from '../api/admin'
import { errorMessage } from '../api/client'
import ConfirmDialog from '../components/ConfirmDialog'
import { useToast } from '../contexts/ToastContext'
import type { AdminBooking, AdminDashboard, EventItem, EventPayload } from '../types'

function blankForm(): EventPayload {
  return { eventCode: '', name: '', description: '', venue: '', category: 'Music', eventDate: '', ticketPrice: 0, totalSeats: 1, imageUrl: '' }
}

function dateField(date?: string) {
  if (!date) return ''
  const d = new Date(date)
  return new Date(d.getTime() - d.getTimezoneOffset() * 60000).toISOString().slice(0, 16)
}

function formatDate(date: string) {
  return new Date(date).toLocaleDateString(undefined, { month: 'short', day: 'numeric', year: 'numeric' })
}

function formatMoney(value: number) {
  return `₹${Number(value).toLocaleString('en-IN')}`
}

export default function AdminPage() {
  const [events, setEvents] = useState<EventItem[]>([])
  const [dashboard, setDashboard] = useState<AdminDashboard | null>(null)
  const [bookings, setBookings] = useState<AdminBooking[]>([])
  const [eventPageIndex, setEventPageIndex] = useState(0)
  const [bookingPageIndex, setBookingPageIndex] = useState(0)
  const [eventTotalPages, setEventTotalPages] = useState(0)
  const [bookingTotalPages, setBookingTotalPages] = useState(0)
  const [form, setForm] = useState<EventPayload>(blankForm())
  const [editing, setEditing] = useState<number | null>(null)
  const [loading, setLoading] = useState(true)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [deleteTarget, setDeleteTarget] = useState<EventItem | null>(null)
  const [seatCounts, setSeatCounts] = useState<Record<number, number>>({})
  const notify = useToast()

  const load = useCallback(() => {
    Promise.all([
      getAdminEvents(eventPageIndex),
      getAdminDashboard(),
      getAdminBookings(bookingPageIndex),
    ]).then(([eventPage, summary, bookingPage]) => {
      setDashboard(summary)
      setBookings(bookingPage.content)
      setBookingTotalPages(bookingPage.totalPages)
      if (eventPageIndex > 0 && eventPage.content.length === 0) {
        setEventPageIndex(eventPageIndex - 1)
        return
      }
      setEvents(eventPage.content)
      setEventTotalPages(eventPage.totalPages)
      setError('')
    }).catch((e: unknown) => {
      setError(errorMessage(e, 'Could not load admin data.'))
    }).finally(() => setLoading(false))
  }, [eventPageIndex, bookingPageIndex])

  useEffect(load, [load])

  const setField = (key: keyof EventPayload, value: string | number) => {
    setForm((current) => ({ ...current, [key]: value }))
  }

  const startEdit = (event: EventItem) => {
    setEditing(event.id)
    setForm({
      eventCode: event.eventCode,
      name: event.name,
      description: event.description,
      venue: event.venue,
      category: event.category,
      eventDate: dateField(event.eventDate),
      ticketPrice: Number(event.ticketPrice),
      totalSeats: event.totalSeats,
      imageUrl: event.imageUrl ?? '',
    })
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  const reset = () => {
    setEditing(null)
    setForm(blankForm())
    setError('')
  }

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setError('')
    setBusy(true)
    try {
      if (editing) await updateEvent(editing, form)
      else await createEvent(form)
      notify(editing ? 'Event details updated.' : 'Your event is live.')
      reset()
      load()
    } catch (err) {
      setError(errorMessage(err, 'Could not save this event.'))
    } finally {
      setBusy(false)
    }
  }

  const doDelete = async () => {
    if (!deleteTarget) return
    setBusy(true)
    try {
      await deleteEvent(deleteTarget.id)
      notify('Event removed.')
      setDeleteTarget(null)
      load()
    } catch (err) {
      notify(errorMessage(err), 'error')
    } finally {
      setBusy(false)
    }
  }

  const doAddSeats = async (event: EventItem) => {
    const seats = seatCounts[event.id] ?? 0
    if (!Number.isInteger(seats) || seats < 1) {
      notify('Enter a whole number greater than zero.', 'error')
      return
    }
    try {
      await addSeats(event.id, seats)
      notify(`${seats} seats added.`)
      setSeatCounts((old) => ({ ...old, [event.id]: 0 }))
      load()
    } catch (err) {
      notify(errorMessage(err), 'error')
    }
  }

  return (
    <section className="admin-page content-width">
      <div className="admin-heading">
        <div>
          <div className="eyebrow">Behind the scenes</div>
          <h1>Make good things <em>happen.</em></h1>
          <p>Give people something worth showing up for.</p>
        </div>
        <span className="admin-badge"><Users size={15} /> ADMIN SPACE</span>
      </div>

      {error && <div className="form-alert admin-load-error" role="alert">{error}</div>}

      <section className="admin-overview" aria-label="Booking statistics">
        <div className="admin-stats">
          <article className="admin-stat"><span>Total events</span><strong>{dashboard?.totalEvents ?? '—'}</strong></article>
          <article className="admin-stat"><span>Total bookings</span><strong>{dashboard?.totalBookings ?? '—'}</strong></article>
          <article className="admin-stat"><span>Available tickets</span><strong>{dashboard?.availableTickets ?? '—'}</strong></article>
          <article className="admin-stat"><span>Confirmed revenue</span><strong>{dashboard ? formatMoney(dashboard.confirmedRevenue) : '—'}</strong></article>
        </div>
        <div className="admin-stat-detail">
          <span><i className="stat-dot stat-dot-confirmed" />Confirmed bookings <strong>{dashboard?.confirmedBookings ?? '—'}</strong></span>
          <span><i className="stat-dot stat-dot-cancelled" />Cancelled bookings <strong>{dashboard?.cancelledBookings ?? '—'}</strong></span>
          <span><i className="stat-dot stat-dot-tickets" />Tickets sold <strong>{dashboard?.ticketsSold ?? '—'}</strong></span>
        </div>
      </section>

      <div className="admin-layout">
        <form className="admin-form-card" onSubmit={submit}>
          <div className="admin-form-heading">
            <span className="admin-form-icon">{editing ? <Edit3 /> : <Plus />}</span>
            <div><h2>{editing ? 'Edit event' : 'Create an event'}</h2><p>{editing ? 'Update the details people will see.' : 'Put something good on the calendar.'}</p></div>
          </div>
          <div className="admin-fields">
            <label>Event code<input required maxLength={40} value={form.eventCode} onChange={(e) => setField('eventCode', e.target.value)} placeholder="e.g. FRIDAY-JAZZ" /></label>
            <label>Event name<input required maxLength={180} value={form.name} onChange={(e) => setField('name', e.target.value)} placeholder="A Night of Live Jazz" /></label>
            <label className="field-span">Description<textarea required rows={4} maxLength={5000} value={form.description} onChange={(e) => setField('description', e.target.value)} placeholder="What makes this one worth going to?" /></label>
            <label>Venue<input required value={form.venue} onChange={(e) => setField('venue', e.target.value)} placeholder="Venue or location" /></label>
            <label>Category<select value={form.category} onChange={(e) => setField('category', e.target.value)}>{['Music', 'Arts', 'Food', 'Sports', 'Comedy', 'Community', 'Other'].map((x) => <option key={x}>{x}</option>)}</select></label>
            <label>Event date &amp; time<input required type="datetime-local" value={form.eventDate} onChange={(e) => setField('eventDate', e.target.value)} /></label>
            <label>Price per ticket (₹)<input required type="number" min="0.01" step="0.01" value={form.ticketPrice || ''} onChange={(e) => setField('ticketPrice', Number(e.target.value))} /></label>
            <label>Capacity<input required type="number" min="1" step="1" value={form.totalSeats || ''} onChange={(e) => setField('totalSeats', Number(e.target.value))} /></label>
            <label className="field-span">Image URL <span className="field-optional">(optional)</span><input type="url" value={form.imageUrl ?? ''} onChange={(e) => setField('imageUrl', e.target.value)} placeholder="https://…" /></label>
          </div>
          {error && <div className="form-alert" role="alert">{error}</div>}
          <div className="admin-form-actions">
            <button className="button button-coral" disabled={busy}>{busy ? 'Saving…' : editing ? 'Save changes' : 'Publish event'} <ArrowUpRight size={16} /></button>
            {editing && <button className="button button-quiet" type="button" onClick={reset}>Cancel edit</button>}
          </div>
        </form>

        <section className="admin-events" aria-labelledby="admin-events-heading">
          <div className="admin-events-heading">
            <div><div className="eyebrow">Your calendar</div><h2 id="admin-events-heading">Live &amp; upcoming</h2></div>
            <span>{events.length} listed</span>
          </div>
          {loading ? <div className="skeleton skeleton-image" /> : !events.length ? (
            <div className="admin-empty"><CalendarDays /><strong>Your calendar is open.</strong><span>Publish your first event to get started.</span></div>
          ) : (
            <div className="admin-table-wrap">
              <table className="admin-table" aria-label="Event management">
                <thead><tr><th>Event</th><th>Date &amp; venue</th><th>Seats</th><th>Actions</th></tr></thead>
                <tbody>{events.map((event) => (
                  <tr key={event.id}>
                    <td><h3>{event.name}</h3><small>{event.eventCode} · {event.category}</small></td>
                    <td><span>{formatDate(event.eventDate)}</span><small>{event.venue}</small></td>
                    <td><span><strong>{event.availableSeats}</strong> / {event.totalSeats} available</span><div className="admin-seat-control"><input aria-label={`Seats to add for ${event.name}`} type="number" min="1" step="1" value={seatCounts[event.id] ?? ''} onChange={(e) => setSeatCounts((old) => ({ ...old, [event.id]: Number(e.target.value) }))} placeholder="Seats" /><button aria-label={`Add seats to ${event.name}`} onClick={() => doAddSeats(event)}><Check size={15} /></button></div></td>
                    <td><div className="admin-table-actions"><button aria-label={`Edit ${event.name}`} onClick={() => startEdit(event)}><Edit3 size={15} /></button><button aria-label={`Delete ${event.name}`} onClick={() => setDeleteTarget(event)}><Trash2 size={15} /></button></div></td>
                  </tr>
                ))}</tbody>
              </table>
            </div>
          )}
          {eventTotalPages > 1 && <div className="admin-pagination"><button type="button" disabled={eventPageIndex === 0} onClick={() => setEventPageIndex((page) => page - 1)}>Previous events</button><span>Page {eventPageIndex + 1} of {eventTotalPages}</span><button type="button" disabled={eventPageIndex + 1 >= eventTotalPages} onClick={() => setEventPageIndex((page) => page + 1)}>Next events</button></div>}
        </section>
      </div>

      <section className="admin-booking-panel" aria-labelledby="admin-bookings-heading">
        <div className="admin-events-heading">
          <div><div className="eyebrow">Attendee activity</div><h2 id="admin-bookings-heading">Recent bookings</h2></div>
          <span>{dashboard?.totalBookings ?? 0} total</span>
        </div>
        {loading ? <div className="skeleton skeleton-image" /> : !bookings.length ? (
          <div className="admin-empty"><Users /><strong>No bookings yet.</strong><span>New reservations will appear here.</span></div>
        ) : (
          <div className="admin-table-wrap">
            <table className="admin-table admin-booking-table" aria-label="Recent bookings">
              <thead><tr><th>Booking</th><th>Attendee</th><th>Event</th><th>Tickets</th><th>Amount</th><th>Status</th></tr></thead>
              <tbody>{bookings.map((booking) => (
                <tr key={booking.id}>
                  <td><strong>{booking.bookingReference}</strong><small>{formatDate(booking.bookingDate)}</small></td>
                  <td><span>{booking.attendeeName}</span><small>{booking.attendeeEmail}</small></td>
                  <td><span>{booking.eventName}</span><small>{booking.venue}</small></td>
                  <td>{booking.tickets}</td>
                  <td>{formatMoney(booking.totalPrice)}</td>
                  <td><span className={`admin-booking-status status-${booking.status.toLowerCase()}`}>{booking.status === 'CONFIRMED' ? 'Confirmed' : 'Cancelled'}</span></td>
                </tr>
              ))}</tbody>
            </table>
          </div>
        )}
        {bookingTotalPages > 1 && <div className="admin-pagination"><button type="button" disabled={bookingPageIndex === 0} onClick={() => setBookingPageIndex((page) => page - 1)}>Previous bookings</button><span>Page {bookingPageIndex + 1} of {bookingTotalPages}</span><button type="button" disabled={bookingPageIndex + 1 >= bookingTotalPages} onClick={() => setBookingPageIndex((page) => page + 1)}>Next bookings</button></div>}
      </section>

      {deleteTarget && <ConfirmDialog title="Remove this event?" confirmLabel="Remove event" busy={busy} onConfirm={doDelete} onClose={() => setDeleteTarget(null)}>Remove “{deleteTarget.name}” from your event calendar? Events with booking history are protected.</ConfirmDialog>}
    </section>
  )
}
