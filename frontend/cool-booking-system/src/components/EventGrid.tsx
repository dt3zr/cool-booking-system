import type { EventSummary } from '../api/events.ts'
import { EventCard } from './EventCard.tsx'
import styles from './eventgrid.module.css'

interface Props {
  events: EventSummary[]
  headingLevel?: 'h2' | 'h3'
  /** Shows the first event larger, for the hero. */
  highlightFirst?: boolean
}

export function EventGrid({ events, headingLevel, highlightFirst = false }: Props) {
  return (
    <ul className={highlightFirst ? `${styles.grid} ${styles.highlight}` : styles.grid}>
      {events.map((event) => (
        <li key={event.slug}>
          <EventCard event={event} headingLevel={headingLevel} />
        </li>
      ))}
    </ul>
  )
}
