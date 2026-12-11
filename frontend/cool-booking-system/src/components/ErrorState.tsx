import { Link, useRevalidator } from 'react-router'
import styles from './states.module.css'

/** Shown in place of a page whose data failed to load (SRS §12). */
export function ErrorState() {
  const revalidator = useRevalidator()
  return (
    <div className={styles.state} role="alert">
      <meta name="robots" content="noindex" />
      <h1>Something went wrong</h1>
      <p>We couldn't load this page. Please try again.</p>
      <p>
        <button
          type="button"
          onClick={() => revalidator.revalidate()}
          disabled={revalidator.state === 'loading'}
        >
          Try again
        </button>
      </p>
      <p>
        <Link to="/">Go to the home page</Link>
      </p>
    </div>
  )
}
