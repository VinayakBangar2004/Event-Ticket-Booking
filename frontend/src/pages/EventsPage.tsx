import { useEffect, useState, type FormEvent } from 'react'
import { Search, SlidersHorizontal, X } from 'lucide-react'
import { useSearchParams } from 'react-router-dom'
import { getEvents, type EventFilters } from '../api/events'
import { errorMessage } from '../api/client'
import EventCard from '../components/EventCard'
import LoadingGrid from '../components/LoadingGrid'
import type { EventItem, Page } from '../types'

const categories = ['Music', 'Arts', 'Food', 'Sports', 'Comedy', 'Community']

export default function EventsPage() {
  const [params, setParams] = useSearchParams()
  const [name, setName] = useState(params.get('name') ?? '')
  const [sort, setSort] = useState(params.get('sort') ?? 'eventDate,asc')
  const [venue, setVenue] = useState('')
  const [category, setCategory] = useState(params.get('category') ?? '')
  const [minPrice, setMinPrice] = useState('')
  const [maxPrice, setMaxPrice] = useState('')
  const [fromDate, setFromDate] = useState('')
  const [toDate, setToDate] = useState('')
  const [page, setPage] = useState<Page<EventItem> | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const urlName = params.get('name') ?? ''
  const urlCategory = params.get('category') ?? ''
  const urlSort = params.get('sort') ?? 'eventDate,asc'
  const query = params.toString()

  useEffect(() => {
    setName(urlName)
    setCategory(urlCategory)
  }, [urlName, urlCategory])

  useEffect(() => setSort(urlSort), [urlSort])

  useEffect(() => {
    let active = true
    setLoading(true)
    const current = new URLSearchParams(query)
    const filters: EventFilters = {
      name: current.get('name') || undefined,
      category: current.get('category') || undefined,
      venue: venue || undefined,
      minPrice: minPrice ? Number(minPrice) : undefined,
      maxPrice: maxPrice ? Number(maxPrice) : undefined,
      fromDate: fromDate || undefined,
      toDate: toDate || undefined,
      page: Number(current.get('page') ?? 0),
      sort: current.get('sort') ?? 'eventDate,asc',
    }
    getEvents(filters)
      .then((data) => { if (active) { setPage(data); setError('') } })
      .catch((e: unknown) => { if (active) setError(errorMessage(e, 'Could not load events.')) })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [query, venue, minPrice, maxPrice, fromDate, toDate])

  const submit = (event: FormEvent) => {
    event.preventDefault()
    const next = new URLSearchParams()
    if (name.trim()) next.set('name', name.trim())
    if (category) next.set('category', category)
    next.set('sort', sort)
    setParams(next)
  }
  const clear = () => {
    setName(''); setVenue(''); setCategory(''); setMinPrice(''); setMaxPrice(''); setFromDate(''); setToDate(''); setSort('eventDate,asc'); setParams({})
  }
  const changeSort = (value: string) => {
    setSort(value)
    setParams((previous) => {
      const next = new URLSearchParams(previous)
      next.set('sort', value)
      next.delete('page')
      return next
    })
  }
  const movePage = (offset: number) => setParams((previous) => {
    const next = new URLSearchParams(previous)
    next.set('page', String((page?.number ?? 0) + offset))
    return next
  })

  return <section className="events-page content-width">
    <div className="page-intro"><div className="eyebrow">Go on, make a plan</div><h1>Find your <em>next thing.</em></h1><p>Small rooms, big stages, and everything that makes a city feel like yours.</p></div>
    <form className="filter-panel" onSubmit={submit}>
      <div className="filter-search"><Search size={18} /><input aria-label="Search event name" placeholder="Search by event name" value={name} onChange={(e) => setName(e.target.value)} /><button className="button button-dark" type="submit">Search</button></div>
      <div className="filter-controls">
        <label>Where<input aria-label="Venue" placeholder="Venue or neighborhood" value={venue} onChange={(e) => setVenue(e.target.value)} /></label>
        <label>Category<select aria-label="Category" value={category} onChange={(e) => setCategory(e.target.value)}><option value="">All events</option>{categories.map((item) => <option key={item}>{item}</option>)}</select></label>
        <label>Min. price<input aria-label="Minimum price" type="number" min="0" placeholder="₹ 0" value={minPrice} onChange={(e) => setMinPrice(e.target.value)} /></label>
        <label>Max. price<input aria-label="Maximum price" type="number" min="0" placeholder="No limit" value={maxPrice} onChange={(e) => setMaxPrice(e.target.value)} /></label>
        <label>From<input aria-label="Start date" type="datetime-local" value={fromDate} onChange={(e) => setFromDate(e.target.value)} /></label>
        <label>Until<input aria-label="End date" type="datetime-local" value={toDate} onChange={(e) => setToDate(e.target.value)} /></label>
        <button className="filter-clear" type="button" onClick={clear}><X size={15} /> Clear</button>
      </div>
    </form>
    <div className="results-bar"><div><SlidersHorizontal size={15} /> <span>{page?.totalElements ?? 0} upcoming events</span></div><label className="results-sorted">Sort by<select aria-label="Sort events" value={sort} onChange={(e) => changeSort(e.target.value)}><option value="eventDate,asc">Soonest</option><option value="ticketPrice,asc">Price: low to high</option><option value="ticketPrice,desc">Price: high to low</option><option value="name,asc">Name: A to Z</option></select></label></div>
    {error && <div className="inline-error">{error}</div>}
    {loading ? <LoadingGrid /> : page?.content.length ? <div className="event-grid">{page.content.map((event) => <EventCard event={event} key={event.id} />)}</div> : <div className="empty-state"><span className="empty-icon"><Search /></span><h3>No events found just yet.</h3><p>Try a different search, or clear your filters to see everything coming up.</p><button className="button button-outline" onClick={clear}>Clear filters</button></div>}
    <div className="pagination-row">{page?.totalPages && page.totalPages > 1 && <><button className="button button-outline" disabled={page.first} onClick={() => movePage(-1)}>Previous</button><span>Page {page.number + 1} of {page.totalPages}</span><button className="button button-outline" disabled={page.last} onClick={() => movePage(1)}>Next</button></>}</div>
  </section>
}
