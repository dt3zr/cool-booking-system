import { screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { detail, problem, stubApi, summary } from '../../test/api.ts'
import { renderAt } from '../../test/render.tsx'

afterEach(() => vi.unstubAllGlobals())

const eventApi = {
  '/api/events/marina-jazz-nights': detail(),
  '/api/events/marina-jazz-nights/related': [summary({ slug: 'other', title: 'Another night' })],
}

describe('event details page', () => {
  it('offers the report link, related events and a way back', async () => {
    stubApi(eventApi)

    renderAt('/events/marina-jazz-nights')

    await screen.findByRole('heading', { level: 1, name: 'Marina Jazz Nights' })
    expect(screen.getByRole('link', { name: 'Report listing' })).toHaveAttribute(
      'href',
      '/events/marina-jazz-nights/report',
    )
    expect(
      within(screen.getByRole('region', { name: 'Related events' })).getByRole('link', {
        name: 'Another night',
      }),
    ).toBeInTheDocument()
    expect(screen.getByRole('link', { name: /Back to events/ })).toHaveAttribute('href', '/events')
  })

  it('[FR-CAT-14] links back to the search it was opened from', async () => {
    stubApi(eventApi)
    const user = userEvent.setup()
    renderAt('/events?q=jazz&region=CENTRAL')

    await user.click(await screen.findByRole('link', { name: 'Marina Jazz Nights' }))

    expect(await screen.findByRole('link', { name: /Back to events/ })).toHaveAttribute(
      'href',
      '/events?q=jazz&region=CENTRAL',
    )
  })

  it('[FR-DET-07] shows the not-found page for an event that is not public', async () => {
    stubApi({ '/api/events/gone': problem(404) })

    renderAt('/events/gone')

    expect(await screen.findByRole('heading', { name: 'Page not found' })).toBeInTheDocument()
    expect(document.querySelector('meta[name="robots"]')).toHaveAttribute('content', 'noindex')
  })

  it('still shows the event if related events fail to load', async () => {
    stubApi({ ...eventApi, '/api/events/marina-jazz-nights/related': problem(500) })

    renderAt('/events/marina-jazz-nights')

    expect(await screen.findByRole('heading', { level: 1 })).toHaveTextContent('Marina Jazz Nights')
    expect(screen.queryByRole('region', { name: 'Related events' })).not.toBeInTheDocument()
  })
})
