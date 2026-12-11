import { screen } from '@testing-library/react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { detail, stubApi } from '../test/api.ts'
import { renderAt } from '../test/render.tsx'

beforeEach(() => {
  stubApi({
    '/api/events/some-show': detail({ slug: 'some-show', title: 'Some Show' }),
    '/api/events/some-show/related': [],
  })
})

afterEach(() => vi.unstubAllGlobals())

const robots = () => document.querySelector('meta[name="robots"]')

describe('route table', () => {
  // SRS §5.2
  it.each([
    ['/', 'Discover events in Singapore'],
    ['/events', 'Events'],
    ['/events/some-show', 'Some Show'],
    ['/events/some-show/report', 'Report listing'],
    ['/my-events', 'My Events'],
    ['/my-events/new', 'Create event'],
    ['/my-events/42/edit', 'Edit event'],
    ['/my-events/42/preview', 'Preview and publish'],
    ['/my-events/42/published', 'Event published'],
    ['/sign-in', 'Sign in'],
    ['/register', 'Register'],
    ['/verify-email', 'Verify your email'],
    ['/forgot-password', 'Forgot password'],
    ['/reset-password', 'Reset password'],
    ['/account', 'Account settings'],
    ['/privacy', 'Privacy notice'],
    ['/terms', 'Terms of use and event content rules'],
    ['/ops/sign-in', 'Operator sign in'],
    ['/ops/reports', 'Reports'],
    ['/ops/events', 'Event lookup'],
    ['/ops/accounts', 'Account lookup'],
  ])('renders %s', async (path, heading) => {
    renderAt(path)

    expect(await screen.findByRole('heading', { level: 1, name: heading })).toBeInTheDocument()
  })

  it('shows a noindex not-found page for unknown routes', async () => {
    renderAt('/no/such/page')

    expect(await screen.findByRole('heading', { name: 'Page not found' })).toBeInTheDocument()
    expect(robots()).toHaveAttribute('content', 'noindex')
  })

  it('leaves public pages indexable', async () => {
    renderAt('/events')

    await screen.findByRole('heading', { level: 1 })
    expect(robots()).toBeNull()
  })

  it('does not link to the operator console from the public shell', async () => {
    renderAt('/')

    await screen.findByRole('heading', { level: 1 })
    const targets = screen.getAllByRole('link').map((link) => link.getAttribute('href'))
    expect(targets.filter((href) => href?.startsWith('/ops'))).toEqual([])
  })
})
