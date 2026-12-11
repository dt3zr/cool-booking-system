import { vi } from 'vitest'
import type { Category, EventDetail, EventSummary, SearchResult } from '../api/events.ts'

export const categories: Category[] = [
  { key: 'concert', label: 'Concert', active: true },
  { key: 'comedy', label: 'Comedy', active: true },
  { key: 'retired', label: 'Retired', active: false },
]

export function summary(overrides: Partial<EventSummary> = {}): EventSummary {
  return {
    slug: 'marina-jazz-nights',
    title: 'Marina Jazz Nights',
    category: { key: 'concert', label: 'Concert' },
    summary: 'An evening of big band standards.',
    // 7:30 pm to 10:00 pm in Singapore.
    startAt: '2027-01-08T11:30:00Z',
    endAt: '2027-01-08T14:00:00Z',
    venueName: 'Esplanade Concert Hall',
    region: 'CENTRAL',
    temporalStatus: 'UPCOMING',
    ...overrides,
  }
}

export function detail(overrides: Partial<EventDetail> = {}): EventDetail {
  return {
    ...summary(),
    descriptionHtml: '<p>Two sets with a <strong>short</strong> interval.</p>',
    venueAddress: '1 Esplanade Drive, Singapore 038981',
    organiserName: 'Bay Sound Company',
    organiserEmail: null,
    admissionInfo: null,
    accessibilityInfo: null,
    ...overrides,
  }
}

export function results(items: EventSummary[], overrides: Partial<SearchResult> = {}): SearchResult {
  return { items, page: 1, pageSize: 12, total: items.length, ...overrides }
}

export const problem = (status: number, body: object = {}) =>
  new Response(JSON.stringify({ status, ...body }), {
    status,
    headers: { 'Content-Type': 'application/problem+json' },
  })

type Reply = unknown | ((url: URL) => unknown)

/**
 * Replaces `fetch` with a fake API keyed by path. A reply is a JSON body, a
 * `Response`, or a function of the URL returning either. Other paths get a 404.
 */
export function stubApi(replies: Record<string, Reply> = {}) {
  const all: Record<string, Reply> = {
    '/api/categories': categories,
    '/api/events': results([summary()]),
    '/api/collections/featured': [summary()],
    '/api/collections/recent': [summary()],
    ...replies,
  }
  const fetchMock = vi.fn(async (input: RequestInfo | URL) => {
    const url = new URL(String(input), 'http://localhost')
    if (!(url.pathname in all)) return problem(404)
    const reply = all[url.pathname]
    const body = typeof reply === 'function' ? reply(url) : reply
    return body instanceof Response ? body.clone() : Response.json(body)
  })
  vi.stubGlobal('fetch', fetchMock)
  return fetchMock
}
