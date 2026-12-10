import { Link } from 'react-router'

/** Also the view for any event that is not publicly visible (TR-04). */
export function NotFoundPage() {
  return (
    <>
      <meta name="robots" content="noindex" />
      <h1>Page not found</h1>
      <p>The page you were looking for isn't available.</p>
      <p>
        <Link to="/events">Browse events</Link>
      </p>
    </>
  )
}
