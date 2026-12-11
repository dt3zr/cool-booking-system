import type { LoaderFunctionArgs } from 'react-router'
import { ApiError, type FieldViolation } from '../../api/client.ts'
import {
  getCategories,
  getEvent,
  getFeaturedEvents,
  getRecentEvents,
  getRelatedEvents,
  searchEvents,
  type SearchResult,
} from '../../api/events.ts'

export async function homeLoader({ request }: LoaderFunctionArgs) {
  const options = { signal: request.signal }
  const [featured, upcoming, recent, categories] = await Promise.all([
    getFeaturedEvents(options),
    // The unfiltered catalogue is the upcoming and ongoing events, soonest first.
    searchEvents(new URLSearchParams(), options),
    getRecentEvents(options),
    getCategories(options),
  ])
  return { featured, upcoming: upcoming.items, recent, categories }
}

type SearchOutcome =
  | { result: SearchResult; errors: FieldViolation[] }
  | { result: null; errors: FieldViolation[] }

export async function catalogueLoader({ request }: LoaderFunctionArgs) {
  const options = { signal: request.signal }
  const search = async (): Promise<SearchOutcome> => {
    try {
      return { result: await searchEvents(new URL(request.url).searchParams, options), errors: [] }
    } catch (error) {
      // Invalid criteria are shown on the form; other failures replace the page.
      if (error instanceof ApiError && error.status === 400) {
        return { result: null, errors: error.fieldErrors }
      }
      throw error
    }
  }
  const [categories, outcome] = await Promise.all([getCategories(options), search()])
  return { categories, ...outcome }
}

/** `event` is null when there is no publicly visible event at this address. */
export async function eventDetailsLoader({ request, params }: LoaderFunctionArgs) {
  const options = { signal: request.signal }
  const slug = params.slug!
  try {
    const [event, related] = await Promise.all([
      getEvent(slug, options),
      // Related events are optional, so their failure doesn't hide the page.
      getRelatedEvents(slug, options).catch(() => []),
    ])
    return { event, related }
  } catch (error) {
    if (error instanceof ApiError && error.status === 404) {
      return { event: null, related: [] }
    }
    throw error
  }
}
