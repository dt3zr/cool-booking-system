import type { ReactNode } from 'react'
import type { LoaderFunction, RouteObject } from 'react-router'
import { ErrorState } from '../components/ErrorState.tsx'
import { CataloguePage } from '../features/discovery/CataloguePage.tsx'
import { EventDetailsPage } from '../features/discovery/EventDetailsPage.tsx'
import { HomePage } from '../features/discovery/HomePage.tsx'
import { catalogueLoader, eventDetailsLoader, homeLoader } from '../features/discovery/loaders.ts'
import { AppShell } from './AppShell.tsx'
import { NotFoundPage } from './NotFoundPage.tsx'
import { OpsShell } from './OpsShell.tsx'
import { PlaceholderPage } from './PlaceholderPage.tsx'

const page = (path: string, title: string): RouteObject => ({
  path,
  element: <PlaceholderPage title={title} />,
})

/** A page that loads its data before rendering. */
const dataPage = (path: string, element: ReactNode, loader: LoaderFunction): RouteObject => ({
  path,
  element,
  loader,
  errorElement: <ErrorState />,
  hydrateFallbackElement: <p role="status">Loading…</p>,
})

/** One entry for every route in SRS §5.2. */
export const routes: RouteObject[] = [
  {
    element: <AppShell />,
    children: [
      dataPage('/', <HomePage />, homeLoader),
      dataPage('/events', <CataloguePage />, catalogueLoader),
      dataPage('/events/:slug', <EventDetailsPage />, eventDetailsLoader),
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
