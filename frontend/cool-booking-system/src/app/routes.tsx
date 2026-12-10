import type { RouteObject } from 'react-router'
import { AppShell } from './AppShell.tsx'
import { NotFoundPage } from './NotFoundPage.tsx'
import { OpsShell } from './OpsShell.tsx'
import { PlaceholderPage } from './PlaceholderPage.tsx'

const page = (path: string, title: string): RouteObject => ({
  path,
  element: <PlaceholderPage title={title} />,
})

/** One entry for every route in SRS §5.2. */
export const routes: RouteObject[] = [
  {
    element: <AppShell />,
    children: [
      page('/', 'Home'),
      page('/events', 'Events'),
      page('/events/:slug', 'Event details'),
      page('/events/:slug/report', 'Report listing'),
      page('/my-events', 'My Events'),
      page('/my-events/new', 'Create event'),
      page('/my-events/:eventId/edit', 'Edit event'),
      page('/my-events/:eventId/preview', 'Preview and publish'),
      page('/my-events/:eventId/published', 'Event published'),
      page('/sign-in', 'Sign in'),
      page('/register', 'Register'),
      page('/verify-email', 'Verify your email'),
      page('/forgot-password', 'Forgot password'),
      page('/reset-password', 'Reset password'),
      page('/account', 'Account settings'),
      page('/privacy', 'Privacy notice'),
      page('/terms', 'Terms of use and event content rules'),
      { path: '*', element: <NotFoundPage /> },
    ],
  },
  {
    element: <OpsShell />,
    children: [
      page('/ops/sign-in', 'Operator sign in'),
      page('/ops/reports', 'Reports'),
      page('/ops/events', 'Event lookup'),
      page('/ops/accounts', 'Account lookup'),
    ],
  },
]
