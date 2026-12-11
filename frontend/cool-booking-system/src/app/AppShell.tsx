import {
  Link,
  NavLink,
  Outlet,
  ScrollRestoration,
  useNavigation,
  type Location,
} from "react-router";
import styles from "./shell.module.css";

// Placeholder until the support address is agreed.
const SUPPORT_EMAIL = "support@example.com";

// The catalogue keeps its scroll position per search, so that "Back to events"
// returns to the same place (FR-CAT-14).
const scrollKey = (location: Location) =>
  location.pathname === "/events"
    ? location.pathname + location.search
    : location.key;

export function AppShell() {
  const navigation = useNavigation();

  return (
    <div className={styles.shell}>
      <a className={styles.skipLink} href="#main">
        Skip to content
      </a>
      <header className={styles.header}>
        <Link className={styles.brand} to="/">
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
      <main id="main" className={styles.main}>
        {navigation.state === "loading" && (
          <p className={styles.loading} role="status">
            Loading…
          </p>
        )}
        <Outlet />
      </main>
      <footer className={styles.footer}>
        <nav aria-label="Footer">
          <Link to="/events">Browse events</Link>
          <Link to="/my-events/new">Create an event</Link>
          <Link to="/privacy">Privacy</Link>
          <Link to="/terms">Terms and content rules</Link>
          <a href={`mailto:${SUPPORT_EMAIL}`}>Contact support</a>
        </nav>
      </footer>
      <ScrollRestoration getKey={scrollKey} />
    </div>
  );
}
