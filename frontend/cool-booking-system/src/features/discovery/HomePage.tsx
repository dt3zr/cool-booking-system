import { Form, Link, useLoaderData } from 'react-router'
import { EmptyState } from '../../components/EmptyState.tsx'
import { EventGrid } from '../../components/EventGrid.tsx'
import styles from './home.module.css'
import type { homeLoader } from './loaders.ts'

const UPCOMING_SHOWN = 8

export function HomePage() {
  const { featured, upcoming, recent, categories } = useLoaderData<typeof homeLoader>()

  return (
    <div className={styles.home}>
      <section className={styles.intro}>
        <h1>Discover events in Singapore</h1>
        <Form className={styles.search} action="/events" role="search" aria-label="Quick search">
          <label htmlFor="quick-search">Search events</label>
          <div>
            <input id="quick-search" type="search" name="q" placeholder="Title, venue or organiser" />
            <button type="submit">Search</button>
          </div>
        </Form>
      </section>

      {featured.length === 0 ? (
        <EmptyState title="No upcoming events yet">
          <p>
            Check back soon, or <Link to="/my-events/new">create the first one</Link>.
          </p>
        </EmptyState>
      ) : (
        <section aria-labelledby="featured-heading">
          <h2 id="featured-heading">Featured events</h2>
          <EventGrid events={featured} highlightFirst />
        </section>
      )}

      {upcoming.length > 0 && (
        <section aria-labelledby="upcoming-heading">
          <h2 id="upcoming-heading">Upcoming and ongoing events</h2>
          <EventGrid events={upcoming.slice(0, UPCOMING_SHOWN)} />
        </section>
      )}

      <section aria-labelledby="categories-heading">
        <h2 id="categories-heading">Browse by category</h2>
        <ul className={styles.categories}>
          {categories
            .filter((category) => category.active)
            .map((category) => (
              <li key={category.key}>
                <Link to={`/events?category=${category.key}`}>{category.label}</Link>
              </li>
            ))}
        </ul>
      </section>

      {recent.length > 0 && (
        <section aria-labelledby="recent-heading">
          <h2 id="recent-heading">Recently published</h2>
          <EventGrid events={recent} />
        </section>
      )}

      <p className={styles.browseAll}>
        <Link to="/events">Browse all events</Link>
      </p>

      <section className={styles.callToAction} aria-labelledby="create-heading">
        <h2 id="create-heading">Organising something?</h2>
        <p>List your event with a free account.</p>
        <Link className={styles.button} to="/my-events/new">
          Create Event
        </Link>
      </section>
    </div>
  )
}
