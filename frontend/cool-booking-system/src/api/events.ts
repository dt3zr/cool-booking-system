import { apiFetch } from './client.ts'

export type Region = 'CENTRAL' | 'NORTH' | 'NORTH_EAST' | 'EAST' | 'WEST'

export type TemporalStatus = 'UPCOMING' | 'ONGOING' | 'ENDED'

export interface Category {
  key: string
  label: string
  active: boolean
}

/** What an event card shows. */
export interface EventSummary {
  slug: string
  title: string
  category: { key: string; label: string }
  summary: string | null
  /** ISO 8601 instants. */
  startAt: string
  endAt: string
  venueName: string
  region: Region
  temporalStatus: TemporalStatus
}

/** What the details page shows. */
export interface EventDetail extends EventSummary {
  descriptionHtml: string
  venueAddress: string
  organiserName: string
  organiserEmail: string | null
  admissionInfo: string | null
  accessibilityInfo: string | null
}

export interface SearchResult {
  items: EventSummary[]
  page: number
  pageSize: number
  total: number
}

interface Options {
  signal?: AbortSignal
}

const eventPath = (slug: string) => `/api/events/${encodeURIComponent(slug)}`

export const getCategories = (options?: Options) => apiFetch<Category[]>('/api/categories', options)

/** Takes the catalogue's query parameters: q, category, region, from, to, sort and page. */
export const searchEvents = (params: URLSearchParams, options?: Options) =>
  apiFetch<SearchResult>(`/api/events?${params}`, options)

export const getEvent = (slug: string, options?: Options) =>
  apiFetch<EventDetail>(eventPath(slug), options)

export const getRelatedEvents = (slug: string, options?: Options) =>
  apiFetch<EventSummary[]>(`${eventPath(slug)}/related`, options)

export const getFeaturedEvents = (options?: Options) =>
  apiFetch<EventSummary[]>('/api/collections/featured', options)

export const getRecentEvents = (options?: Options) =>
  apiFetch<EventSummary[]>('/api/collections/recent', options)
