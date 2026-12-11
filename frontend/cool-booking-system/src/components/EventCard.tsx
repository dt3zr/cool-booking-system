import { Link, useLocation } from 'react-router'
import type { EventSummary } from '../api/events.ts'
import styles from './eventcard.module.css'
import { FallbackArtwork } from './FallbackArtwork.tsx'
import { formatEventTime, REGION_LABELS } from './format.ts'
import { StatusBadge } from './StatusBadge.tsx'

interface Props {
  event: EventSummary
  /** Matches the page's outline. */
  headingLevel?: 'h2' | 'h3'
}

/** The one event card used by every collection (FR-CARD-01). */
export function EventCard({ event, headingLevel: Heading = 'h3' }: Props) {
  const location = useLocation()
  // Lets the details page link back to this search (FR-CAT-14). Related events
  // pass on the search that the visitor came from.
  const state =
    location.pathname === '/events'
      ? { from: `${location.pathname}${location.search}` }
      : location.state

  return (
    <article className={styles.card}>
      <FallbackArtwork categoryKey={event.category.key} />
      <div className={styles.body}>
        <p className={styles.meta}>
          <span>{event.category.label}</span>
          <StatusBadge status={event.temporalStatus} />
        </p>
        <Heading className={styles.title}>
          {/* Stretched over the card, so all of it is clickable. */}
          <Link className={styles.link} to={`/events/${event.slug}`} state={state}>
            {event.title}
          </Link>
        </Heading>
        <p className={styles.when}>{formatEventTime(event.startAt, event.endAt)}</p>
        <p className={styles.where}>
          {event.venueName} · {REGION_LABELS[event.region]}
        </p>
        {event.summary && <p className={styles.summary}>{event.summary}</p>}
      </div>
    </article>
  )
}
