import type { TemporalStatus } from '../api/events.ts'
import styles from './statusbadge.module.css'

/** Upcoming events carry no label. */
export function StatusBadge({ status }: { status: TemporalStatus }) {
  if (status === 'UPCOMING') return null
  return status === 'ONGOING' ? (
    <span className={`${styles.badge} ${styles.ongoing}`}>Happening now</span>
  ) : (
    <span className={`${styles.badge} ${styles.ended}`}>Event Ended</span>
  )
}
