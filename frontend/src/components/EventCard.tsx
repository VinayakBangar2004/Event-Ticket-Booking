import { ArrowUpRight, CalendarDays, MapPin } from 'lucide-react'
import { Link } from 'react-router-dom'
import type { EventItem } from '../types'
export function eventDateLabel(value: string) { return new Intl.DateTimeFormat(undefined, { weekday: 'short', month: 'short', day: 'numeric', hour: 'numeric', minute: '2-digit' }).format(new Date(value)) }
export default function EventCard({ event }: { event: EventItem }) {
  return <article className="event-card">
    <Link className="event-image-link" to={`/events/${event.id}`} aria-label={`View ${event.name}`}>
      {event.imageUrl ? <img className="event-image" src={event.imageUrl} alt="" loading="lazy" /> : <div className={`event-art art-${event.category.toLowerCase().replace(/[^a-z]/g, '').slice(0, 8)}`}><span>{event.category}</span><div className="art-sun" /><div className="art-line art-line-one" /><div className="art-line art-line-two" /></div>}
      <span className="event-category">{event.category}</span><span className="event-arrow"><ArrowUpRight size={18} /></span>
    </Link>
    <div className="event-card-body"><div className="event-date flex items-center gap-1.5"><CalendarDays size={14} />{eventDateLabel(event.eventDate)}</div><h3><Link to={`/events/${event.id}`}>{event.name}</Link></h3><p className="event-location flex items-center gap-1.5"><MapPin size={15} />{event.venue}</p><div className="event-card-bottom"><strong>₹{Number(event.ticketPrice).toLocaleString('en-IN')} <span>/ ticket</span></strong><span className={`seat-count ${event.availableSeats < 10 ? 'seat-low' : ''}`}>{event.availableSeats === 0 ? 'Sold out' : `${event.availableSeats} left`}</span></div></div>
  </article>
}
