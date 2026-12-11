import { Link, useLoaderData, useLocation } from 'react-router'
import { NotFoundPage } from '../../app/NotFoundPage.tsx'
import { EventDetails } from '../../components/EventDetails.tsx'
import { EventGrid } from '../../components/EventGrid.tsx'
import styles from './detailspage.module.css'
import type { eventDetailsLoader } from './loaders.ts'

export function EventDetailsPage() {
  const { event, related } = useLoaderData<typeof eventDetailsLoader>()
  const { state } = useLocation()

  if (!event) return <NotFoundPage />

  // The search the visitor came from, if any (FR-CAT-14).
  const from = (state as { from?: string } | null)?.from

  return (
    <div className={styles.page}>
      <p>
        <Link to={from ?? '/events'}>← Back to events</Link>
      </p>
      <EventDetails event={event} />
      <p>
        <Link to={`/events/${event.slug}/report`}>Report listing</Link>
      </p>
      {related.length > 0 && (
        <section aria-labelledby="related-heading">
          <h2 id="related-heading">Related events</h2>
          <EventGrid events={related} />
        </section>
      )}
    </div>
  )
}
