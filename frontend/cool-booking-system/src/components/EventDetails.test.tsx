import { render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { detail } from '../test/api.ts'
import { EventDetails } from './EventDetails.tsx'

describe('EventDetails', () => {
  it('[FR-DET-03] shows the public fields', () => {
    render(<EventDetails event={detail()} />)

    expect(screen.getByRole('heading', { level: 1, name: 'Marina Jazz Nights' })).toBeInTheDocument()
    expect(screen.getByText('Concert')).toBeInTheDocument()
    expect(screen.getByText(/8 Jan 2027, 7:30\s?pm – 10:00\s?pm SGT/i)).toBeInTheDocument()
    expect(screen.getByText('short').tagName).toBe('STRONG')
    expect(screen.getByText('Central')).toBeInTheDocument()
    expect(screen.getByText(/1 Esplanade Drive/)).toBeInTheDocument()
    expect(screen.getByText('Bay Sound Company')).toBeInTheDocument()
  })

  it('[FR-DET-05] leaves out optional information that was not provided', () => {
    render(<EventDetails event={detail()} />)

    expect(screen.queryByText(/Contact:/)).not.toBeInTheDocument()
    expect(screen.queryByRole('heading', { name: 'Admission information' })).not.toBeInTheDocument()
    expect(screen.queryByRole('heading', { name: 'Accessibility' })).not.toBeInTheDocument()
  })

  it('[FR-DET-05] shows optional information when provided', () => {
    render(
      <EventDetails
        event={detail({
          organiserEmail: 'hello@example.com',
          admissionInfo: 'Ages 13 and above',
          accessibilityInfo: 'Step-free access',
        })}
      />,
    )

    expect(screen.getByText('Contact: hello@example.com')).toBeInTheDocument()
    expect(screen.getByText('Ages 13 and above')).toBeInTheDocument()
    expect(screen.getByText('Step-free access')).toBeInTheDocument()
  })

  it.each([
    ['ONGOING', 'Happening now'],
    ['ENDED', 'Event Ended'],
  ] as const)('[FR-DET-06] labels an %s event', (temporalStatus, label) => {
    render(<EventDetails event={detail({ temporalStatus })} />)

    expect(screen.getByText(label)).toBeInTheDocument()
  })
})
