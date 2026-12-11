import type { Region } from '../api/events.ts'

export const REGION_LABELS: Record<Region, string> = {
  CENTRAL: 'Central',
  NORTH: 'North',
  NORTH_EAST: 'North-East',
  EAST: 'East',
  WEST: 'West',
}

// Events are shown in Singapore time wherever the visitor is (NFR-COMP-04).
const TIME_ZONE = 'Asia/Singapore'

const dateFormat = new Intl.DateTimeFormat('en-SG', {
  timeZone: TIME_ZONE,
  weekday: 'short',
  day: 'numeric',
  month: 'short',
  year: 'numeric',
})

const timeFormat = new Intl.DateTimeFormat('en-SG', {
  timeZone: TIME_ZONE,
  hour: 'numeric',
  minute: '2-digit',
  hour12: true,
})

/** For example "Fri, 1 Jan 2027, 7:00 pm – 10:00 pm SGT". */
export function formatEventTime(startAt: string, endAt: string): string {
  const start = new Date(startAt)
  const end = new Date(endAt)
  const startDate = dateFormat.format(start)
  const endDate = dateFormat.format(end)
  const from = `${startDate}, ${timeFormat.format(start)}`
  const to = startDate === endDate ? timeFormat.format(end) : `${endDate}, ${timeFormat.format(end)}`
  return `${from} – ${to} SGT`
}

/** Formats a calendar date such as "2027-01-01". Anything else is returned unchanged. */
export function formatDate(value: string): string {
  const date = new Date(`${value}T00:00:00+08:00`)
  return /^\d{4}-\d{2}-\d{2}$/.test(value) && !Number.isNaN(date.getTime())
    ? dateFormat.format(date)
    : value
}
