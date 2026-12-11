import type { EventDetail } from '../api/events.ts'
import styles from './eventdetails.module.css'
import { FallbackArtwork } from './FallbackArtwork.tsx'
import { formatEventTime, REGION_LABELS } from './format.ts'
import { StatusBadge } from './StatusBadge.tsx'

/**
 * An event as the public sees it (FR-DET-03–05). Page navigation and actions stay
 * outside, so that the owner's preview can reuse this.
 */
export function EventDetails({ event }: { event: EventDetail }) {
  const region = REGION_LABELS[event.region]
  return (
    <article className={styles.details}>
      <div className={styles.cover}>
        <FallbackArtwork categoryKey={event.category.key} />
      </div>

      <header>
        <p className={styles.meta}>
          <span>{event.category.label}</span>
          <StatusBadge status={event.temporalStatus} />
        </p>
        <h1 className={styles.title}>{event.title}</h1>
        {event.summary && <p className={styles.summary}>{event.summary}</p>}
      </header>

      <dl className={styles.essentials}>
        <div>
          <dt>Date and time</dt>
          <dd>{formatEventTime(event.startAt, event.endAt)}</dd>
        </div>
        <div>
          <dt>Venue</dt>
          <dd>{event.venueName}</dd>
        </div>
        <div>
          <dt>Region</dt>
          <dd>{region}</dd>
        </div>
      </dl>

      <section aria-labelledby="about-heading">
        <h2 id="about-heading">About this event</h2>
        {/* Rendered as stored. Only seeded content exists so far; the server
            must sanitise it before M3 lets anyone write this field. */}
        <div
          className={styles.description}
          dangerouslySetInnerHTML={{ __html: event.descriptionHtml }}
        />
      </section>

      <section aria-labelledby="venue-heading">
        <h2 id="venue-heading">Venue information</h2>
        <address className={styles.address}>
          {event.venueName}
          <br />
          {event.venueAddress}
          <br />
          {region} region
        </address>
      </section>

      <section aria-labelledby="organiser-heading">
        <h2 id="organiser-heading">Organiser</h2>
        <p>{event.organiserName}</p>
        {event.organiserEmail && <p>Contact: {event.organiserEmail}</p>}
      </section>

      {event.admissionInfo && (
        <section aria-labelledby="admission-heading">
          <h2 id="admission-heading">Admission information</h2>
          <p className={styles.preserved}>{event.admissionInfo}</p>
        </section>
      )}

      {event.accessibilityInfo && (
        <section aria-labelledby="accessibility-heading">
          <h2 id="accessibility-heading">Accessibility</h2>
          <p className={styles.preserved}>{event.accessibilityInfo}</p>
        </section>
      )}
    </article>
  )
}
