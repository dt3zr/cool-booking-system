import { screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { problem, results, stubApi, summary } from '../../test/api.ts'
import { renderAt } from '../../test/render.tsx'

afterEach(() => vi.unstubAllGlobals())

const region = (name: string) => screen.getByRole('region', { name })

describe('home page', () => {
  it('shows the featured, upcoming, category and recent sections', async () => {
    stubApi({
      '/api/collections/featured': [
        summary({ slug: 'first', title: 'First' }),
        summary({ slug: 'second', title: 'Second' }),
      ],
    })

    renderAt('/')

    await screen.findByRole('heading', { level: 1 })
    // In the order the API gives them (BR-20).
    expect(
      within(region('Featured events'))
        .getAllByRole('link')
        .map((link) => link.textContent),
    ).toEqual(['First', 'Second'])
    expect(region('Upcoming and ongoing events')).toBeInTheDocument()
    expect(region('Recently published')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Browse all events' })).toHaveAttribute('href', '/events')
    expect(
      within(region('Organising something?')).getByRole('link', { name: 'Create Event' }),
    ).toHaveAttribute('href', '/my-events/new')
  })

  it('[FR-HOME-06] links each active category to the filtered catalogue', async () => {
    stubApi()

    renderAt('/')

    await screen.findByRole('heading', { level: 1 })
    const links = within(region('Browse by category')).getAllByRole('link')
    expect(links.map((link) => link.getAttribute('href'))).toEqual([
      '/events?category=concert',
      '/events?category=comedy',
    ])
  })

  it('[FR-HOME-10] shows a fallback when no events are eligible', async () => {
    stubApi({
      '/api/events': results([]),
      '/api/collections/featured': [],
      '/api/collections/recent': [],
    })

    renderAt('/')

    expect(
      await screen.findByRole('heading', { name: 'No upcoming events yet' }),
    ).toBeInTheDocument()
    expect(screen.queryByRole('region', { name: 'Featured events' })).not.toBeInTheDocument()
    expect(region('Browse by category')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Browse all events' })).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'create the first one' })).toHaveAttribute(
      'href',
      '/my-events/new',
    )
  })

  it('[FR-HOME-05] takes a quick search to the catalogue', async () => {
    stubApi()
    const user = userEvent.setup()
    const router = renderAt('/')

    await user.type(await screen.findByRole('searchbox', { name: 'Search events' }), 'jazz{Enter}')

    await waitFor(() => expect(router.state.location.pathname).toBe('/events'))
    expect(router.state.location.search).toBe('?q=jazz')
  })

  it('shows a recoverable error when loading fails', async () => {
    stubApi({ '/api/collections/featured': problem(503) })

    renderAt('/')

    expect(await screen.findByRole('button', { name: 'Try again' })).toBeInTheDocument()
  })
})
