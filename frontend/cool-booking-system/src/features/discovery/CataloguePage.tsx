import { useEffect, useRef, useState, type SubmitEvent } from 'react'
import { Link, useLoaderData, useNavigate, useSearchParams } from 'react-router'
import type { Category } from '../../api/events.ts'
import { EmptyState } from '../../components/EmptyState.tsx'
import { EventGrid } from '../../components/EventGrid.tsx'
import { formatDate, REGION_LABELS } from '../../components/format.ts'
import styles from './catalogue.module.css'
import type { catalogueLoader } from './loaders.ts'
import {
  activeFilters,
  cataloguePath,
  paramsFromForm,
  withoutFilter,
  withPage,
  withSort,
} from './searchparams.ts'

function filterLabel(key: string, value: string, categories: Category[]): string {
  switch (key) {
    case 'q':
      return `Keyword: ${value}`
    case 'category':
      return categories.find((category) => category.key === value)?.label ?? value
    case 'region':
      return REGION_LABELS[value as keyof typeof REGION_LABELS] ?? value
    case 'from':
      return `From ${formatDate(value)}`
    default:
      return `To ${formatDate(value)}`
  }
}

export function CataloguePage() {
  const { categories, result, errors } = useLoaderData<typeof catalogueLoader>()
  const [params] = useSearchParams()
  const navigate = useNavigate()
  const form = useRef<HTMLFormElement>(null)
  const [filtersOpen, setFiltersOpen] = useState(false)
  const filters = activeFilters(params)
  const query = params.toString()

  // The fields are uncontrolled. When the URL changes (a removed filter, or the
  // back button), put them back in step with it without moving focus.
  useEffect(() => {
    form.current?.reset()
  }, [query])

  function submit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    setFiltersOpen(false)
    navigate(cataloguePath(paramsFromForm(new FormData(event.currentTarget), params)))
  }

  function dateField(name: 'from' | 'to', label: string) {
    const error = errors.find((violation) => violation.field === name)?.message
    return (
      <div className={styles.field}>
        <label htmlFor={`filter-${name}`}>{label}</label>
        <input
          id={`filter-${name}`}
          type="date"
          name={name}
          defaultValue={params.get(name) ?? ''}
          aria-invalid={error ? true : undefined}
          aria-describedby={error ? `filter-${name}-error` : undefined}
        />
        {error && (
          <p id={`filter-${name}-error`} className={styles.error}>
            Error: {error}
          </p>
        )}
      </div>
    )
  }

  function checkboxes(name: string, legend: string, options: [value: string, label: string][]) {
    const selected = params.getAll(name)
    return (
      <fieldset className={styles.group}>
        <legend>{legend}</legend>
        <div>
          {options.map(([value, label]) => (
            <label key={value}>
              <input
                type="checkbox"
                name={name}
                value={value}
                defaultChecked={selected.includes(value)}
              />
              {label}
            </label>
          ))}
        </div>
      </fieldset>
    )
  }

  return (
    <>
      <h1>Events</h1>
      <div className={styles.layout}>
        <form
          ref={form}
          className={styles.filters}
          role="search"
          aria-label="Search and filter events"
          onSubmit={submit}
          noValidate
        >
          <div className={styles.field}>
            <label htmlFor="filter-q">Keyword</label>
            <input id="filter-q" type="search" name="q" defaultValue={params.get('q') ?? ''} />
          </div>
          {/* Small screens only: keeps the results near the top. */}
          <button
            type="button"
            className={styles.toggle}
            aria-expanded={filtersOpen}
            aria-controls="filter-panel"
            onClick={() => setFiltersOpen(!filtersOpen)}
          >
            {filtersOpen ? 'Hide filters' : 'Show filters'}
          </button>
          <div
            id="filter-panel"
            className={filtersOpen ? styles.panel : `${styles.panel} ${styles.collapsed}`}
          >
            {checkboxes(
              'category',
              'Category',
              categories.map((category) => [category.key, category.label]),
            )}
            {checkboxes('region', 'Region', Object.entries(REGION_LABELS))}
            {dateField('from', 'From date')}
            {dateField('to', 'To date')}
          </div>
          <button type="submit" className={styles.apply}>
            Search
          </button>
        </form>

        <section className={styles.results} aria-label="Results">
          <div className={styles.toolbar}>
            <p role="status">
              {result && `${result.total} ${result.total === 1 ? 'event' : 'events'} found`}
            </p>
            <label>
              Sort by
              <select
                value={params.get('sort') === 'recent' ? 'recent' : 'date'}
                onChange={(event) => navigate(cataloguePath(withSort(params, event.target.value)))}
              >
                <option value="date">Event date</option>
                <option value="recent">Recently published</option>
              </select>
            </label>
          </div>

          {filters.length > 0 && (
            <div className={styles.active}>
              <ul aria-label="Active filters">
                {filters.map(({ key, value }) => {
                  const label = filterLabel(key, value, categories)
                  return (
                    <li key={`${key}=${value}`}>
                      <Link
                        to={cataloguePath(withoutFilter(params, key, value))}
                        aria-label={`Remove filter: ${label}`}
                      >
                        {label} <span aria-hidden="true">×</span>
                      </Link>
                    </li>
                  )
                })}
              </ul>
              <Link to="/events">Clear all</Link>
            </div>
          )}

          {!result && (
            <div role="alert">
              <p>We couldn't run this search.</p>
              <ul className={styles.error}>
                {errors.map((error) => (
                  <li key={`${error.field}-${error.message}`}>{error.message}</li>
                ))}
              </ul>
              <Link to="/events">Start again</Link>
            </div>
          )}

          {result && result.total === 0 && (
            <EmptyState title="No events found">
              {filters.length > 0 ? (
                <p>
                  Try different words or fewer filters, or{' '}
                  <Link to="/events">clear all filters and search again</Link>.
                </p>
              ) : (
                <p>
                  There are no upcoming events yet. <Link to="/my-events/new">Create one</Link>.
                </p>
              )}
            </EmptyState>
          )}

          {result && result.total > 0 && result.items.length === 0 && (
            <EmptyState title="There's nothing on this page">
              <p>
                <Link to={cataloguePath(withPage(params, 1))}>Go to the first page</Link>
              </p>
            </EmptyState>
          )}

          {result && result.items.length > 0 && (
            <>
              <EventGrid events={result.items} headingLevel="h2" />
              <Pagination
                page={result.page}
                pages={Math.ceil(result.total / result.pageSize)}
                params={params}
              />
            </>
          )}
        </section>
      </div>
    </>
  )
}

interface PaginationProps {
  page: number
  pages: number
  params: URLSearchParams
}

function Pagination({ page, pages, params }: PaginationProps) {
  if (pages <= 1) return null
  return (
    <nav className={styles.pagination} aria-label="Pagination">
      {page > 1 && <Link to={cataloguePath(withPage(params, page - 1))}>Previous page</Link>}
      <span>
        Page {page} of {pages}
      </span>
      {page < pages && <Link to={cataloguePath(withPage(params, page + 1))}>Next page</Link>}
    </nav>
  )
}
