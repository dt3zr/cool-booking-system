import { Link, NavLink, Outlet, ScrollRestoration } from 'react-router'

// Placeholder until the support address is agreed.
const SUPPORT_EMAIL = 'support@example.com'

export function AppShell() {
  return (
    <div className="shell">
      <a className="skip-link" href="#main">
        Skip to content
      </a>
      <header className="shell-header">
        <Link className="brand" to="/">
          Cool Booking System
        </Link>
        <nav aria-label="Main">
          <NavLink to="/events" end>
            Events
          </NavLink>
          <NavLink to="/my-events/new">Create Event</NavLink>
          <Link to="/events">Search</Link>
          {/* M2 swaps these for the account menu when signed in. */}
          <NavLink to="/sign-in">Sign In</NavLink>
          <NavLink to="/register">Register</NavLink>
        </nav>
      </header>
      <main id="main" className="shell-main">
        <Outlet />
      </main>
      <footer className="shell-footer">
        <nav aria-label="Footer">
          <Link to="/events">Browse events</Link>
          <Link to="/my-events/new">Create an event</Link>
          <Link to="/privacy">Privacy</Link>
          <Link to="/terms">Terms and content rules</Link>
          <a href={`mailto:${SUPPORT_EMAIL}`}>Contact support</a>
        </nav>
      </footer>
      <ScrollRestoration />
    </div>
  )
}
