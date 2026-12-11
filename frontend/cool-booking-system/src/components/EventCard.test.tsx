import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router'
import { describe, expect, it } from 'vitest'
import type { EventSummary } from '../api/events.ts'
import { summary } from '../test/api.ts'
import { EventCard } from './EventCard.tsx'

function renderCard(event: EventSummary) {
  render(
    <MemoryRouter>
      <EventCard event={event} />
    </MemoryRouter>,
  )
}

describe('EventCard', () => {
  it('[FR-CARD-02] shows the title, category, SGT date, venue and region', () => {
    renderCard(summary({ region: 'NORTH_EAST' }))

    expect(screen.getByRole('heading', { name: 'Marina Jazz Nights' })).toBeInTheDocument()
    expect(screen.getByText('Concert')).toBeInTheDocument()
    expect(screen.getByText(/8 Jan 2027, 7:30\s?pm – 10:00\s?pm SGT/i)).toBeInTheDocument()
    expect(screen.getByText('Esplanade Concert Hall · North-East')).toBeInTheDocument()
  })

  it('[FR-CARD-03] links to the details page and falls back to platform artwork', () => {
    renderCard(summary())

    expect(screen.getByRole('link', { name: 'Marina Jazz Nights' })).toHaveAttribute(
      'href',
      '/events/marina-jazz-nights',
    )
    expect(screen.getByTestId('fallback-artwork')).toHaveAttribute('aria-hidden', 'true')
  })

  it('shows both dates for an event that spans days', () => {
    renderCard(summary({ endAt: '2027-01-10T14:00:00Z' }))

    expect(screen.getByText(/8 Jan 2027.*–.*10 Jan 2027.*SGT/)).toBeInTheDocument()
  })

  it('uses the Singapore date for an instant that is still the day before in UTC', () => {
    renderCard(summary({ startAt: '2027-01-08T17:00:00Z', endAt: '2027-01-08T18:00:00Z' }))

    expect(screen.getByText(/9 Jan 2027, 1:00\s?am/i)).toBeInTheDocument()
  })

  it('labels only an ongoing event as happening now', () => {
    renderCard(summary({ temporalStatus: 'ONGOING' }))

    expect(screen.getByText('Happening now')).toBeInTheDocument()
  })

  it('has no status label for an upcoming event', () => {
    renderCard(summary())

    expect(screen.queryByText('Happening now')).not.toBeInTheDocument()
    expect(screen.queryByText('Event Ended')).not.toBeInTheDocument()
  })
})
