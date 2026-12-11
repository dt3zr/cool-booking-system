import styles from './fallbackartwork.module.css'

const TONES = [styles.violet, styles.teal, styles.amber, styles.rose]

/**
 * Platform artwork for an event without a cover. It is decorative, so assistive
 * technology skips it. Colour varies by category.
 */
export function FallbackArtwork({ categoryKey }: { categoryKey: string }) {
  const sum = [...categoryKey].reduce((total, char) => total + char.charCodeAt(0), 0)
  return (
    <svg
      className={`${styles.artwork} ${TONES[sum % TONES.length]}`}
      viewBox="0 0 160 90"
      preserveAspectRatio="xMidYMid slice"
      aria-hidden="true"
      focusable="false"
      data-testid="fallback-artwork"
    >
      <rect className={styles.background} width="160" height="90" />
      <circle className={styles.shape} cx="128" cy="18" r="34" />
      <circle className={styles.shape} cx="38" cy="84" r="46" />
      <path
        className={styles.star}
        d="M80 27l5.3 12 13 1.2-9.8 8.7 2.9 12.8L80 55l-11.4 6.7 2.9-12.8-9.8-8.7 13-1.2z"
      />
    </svg>
  )
}
