import { expect, test, type Page } from '@playwright/test'

// Runs over the demo events seeded by the `local` profile (DemoDataSeeder).

/** A Singapore calendar date, a number of days from today. */
function singaporeDate(daysFromToday: number): string {
  const instant = new Date(Date.now() + daysFromToday * 24 * 60 * 60 * 1000)
  // The en-CA locale writes dates as YYYY-MM-DD.
  return new Intl.DateTimeFormat('en-CA', { timeZone: 'Asia/Singapore' }).format(instant)
}

const results = (page: Page) => page.getByRole('region', { name: 'Results' })
const resultTitles = (page: Page) => results(page).getByRole('heading', { level: 2 })
const filterForm = (page: Page) => page.getByRole('search', { name: 'Search and filter events' })

/** Collects console errors, which include Content Security Policy violations. */
function consoleErrors(page: Page): string[] {
  const errors: string[] = []
  page.on('console', (message) => {
    if (message.type() === 'error') errors.push(message.text())
  })
  page.on('pageerror', (error) => errors.push(error.message))
  return errors
}

test('[AC-01] the home page offers every way into discovery', async ({ page, request }) => {
  const errors = consoleErrors(page)
  const featured = (await (await request.get('/api/collections/featured')).json()) as {
    title: string
    temporalStatus: string
  }[]

  await page.goto('/')

  await expect(page.getByRole('navigation', { name: 'Main' })).toBeVisible()
  await expect(page.getByRole('search', { name: 'Quick search' })).toBeVisible()

  // The hero follows BR-20: ongoing events come before upcoming ones.
  const hero = page.getByRole('region', { name: 'Featured events' })
  await expect(hero.getByRole('heading', { level: 3 })).toHaveText(
    featured.map((event) => event.title),
  )
  const statuses = featured.map((event) => event.temporalStatus)
  expect(statuses[0]).toBe('ONGOING')
  expect(statuses).toEqual([...statuses].sort((a, b) => a.localeCompare(b)))

  await expect(
    page.getByRole('region', { name: 'Upcoming and ongoing events' }).getByRole('article').first(),
  ).toBeVisible()
  await expect(
    page.getByRole('region', { name: 'Browse by category' }).getByRole('link'),
  ).toHaveCount(12)
  await expect(page.getByRole('region', { name: 'Recently published' })).toBeVisible()
  await expect(page.getByRole('link', { name: 'Browse all events' })).toBeVisible()
  await expect(
    page
      .getByRole('region', { name: 'Organising something?' })
      .getByRole('link', { name: 'Create Event' }),
  ).toBeVisible()
  await expect(page.getByRole('contentinfo')).toBeVisible()
  expect(errors).toEqual([])
})

test('[AC-01] the home page has a fallback when no events are eligible', async ({ page }) => {
  await page.route('**/api/collections/*', (route) => route.fulfill({ json: [] }))
  await page.route('**/api/events?*', (route) =>
    route.fulfill({ json: { items: [], page: 1, pageSize: 12, total: 0 } }),
  )

  await page.goto('/')

  await expect(page.getByRole('heading', { name: 'No upcoming events yet' })).toBeVisible()
  await expect(page.getByRole('link', { name: 'Browse all events' })).toBeVisible()
})

test('[AC-02] a card opens the matching details without signing in', async ({ page }) => {
  const errors = consoleErrors(page)
  await page.goto('/')
  const card = page
    .getByRole('region', { name: 'Featured events' })
    .getByRole('article')
    .filter({ hasText: 'Jazz Month at the Arts House' })
  await expect(card).toContainText('Lifestyle / Leisure')
  await expect(card).toContainText('SGT')
  await expect(card).toContainText('The Arts House · Central')
  const when = await card.getByText('SGT').innerText()

  await card.getByRole('link').click()

  await expect(page).toHaveURL('/events/jazz-month-at-the-arts-house')
  const details = page.getByRole('main')
  await expect(
    details.getByRole('heading', { level: 1, name: 'Jazz Month at the Arts House' }),
  ).toBeVisible()
  await expect(details.getByText('Lifestyle / Leisure').first()).toBeVisible()
  await expect(details.getByText(when)).toBeVisible()
  await expect(details.getByRole('heading', { name: 'About this event' })).toBeVisible()
  await expect(details.getByText('Drop in for a different programme')).toBeVisible()
  await expect(details.getByText('1 Old Parliament Lane, Singapore 179429')).toBeVisible()
  await expect(details.getByText('River Quarter Arts')).toBeVisible()
  await expect(details.getByTestId('fallback-artwork').first()).toBeVisible()
  await expect(details.getByRole('link', { name: 'Report listing' })).toBeVisible()

  await details.getByRole('link', { name: /Back to events/ }).click()
  await expect(page.getByRole('heading', { level: 1, name: 'Events' })).toBeVisible()
  expect(errors).toEqual([])
})

test('[AC-03] a search from Home, narrowed in the catalogue, finds exactly the matches', async ({
  page,
}) => {
  const errors = consoleErrors(page)
  await page.goto('/')
  await page.getByRole('searchbox', { name: 'Search events' }).fill('jazz')
  await page.getByRole('searchbox', { name: 'Search events' }).press('Enter')
  await expect(page).toHaveURL('/events?q=jazz')
  await expect(filterForm(page).getByRole('searchbox', { name: 'Keyword' })).toHaveValue('jazz')

  const form = filterForm(page)
  await form.getByRole('checkbox', { name: 'Concert' }).check()
  await form.getByRole('checkbox', { name: 'Lifestyle / Leisure' }).check()
  await form.getByRole('checkbox', { name: 'Central' }).check()
  await form.getByLabel('From date').fill(singaporeDate(0))
  await form.getByLabel('To date').fill(singaporeDate(14))
  await form.getByRole('button', { name: 'Search' }).click()

  // Left out: another category, another region, a later date, a hidden event and
  // a draft. The ongoing event comes first.
  const byDate = ['Jazz Month at the Arts House', 'Marina Jazz Nights', 'Jazz Brunch on the Lawn']
  await expect(results(page).getByRole('status')).toHaveText('3 events found')
  await expect(resultTitles(page)).toHaveText(byDate)

  await page.getByRole('combobox', { name: 'Sort by' }).selectOption('recent')
  await expect(resultTitles(page)).toHaveText([...byDate].reverse())

  // Opening a result and coming back keeps the search (FR-CAT-14).
  const searchUrl = page.url()
  await results(page).getByRole('link', { name: 'Marina Jazz Nights' }).click()
  await page.getByRole('link', { name: /Back to events/ }).click()
  await expect(page).toHaveURL(searchUrl)
  await expect(resultTitles(page)).toHaveCount(3)

  // The URL alone reproduces the search (FR-CAT-15).
  await page.reload()
  await expect(resultTitles(page)).toHaveText([...byDate].reverse())
  await expect(form.getByRole('checkbox', { name: 'Concert' })).toBeChecked()
  expect(errors).toEqual([])
})

test('[AC-03] the same search made from the catalogue finds the same events', async ({ page }) => {
  await page.goto('/events')
  const form = filterForm(page)
  await form.getByRole('searchbox', { name: 'Keyword' }).fill('JAZZ')
  await form.getByRole('checkbox', { name: 'Concert' }).check()
  await form.getByRole('checkbox', { name: 'Lifestyle / Leisure' }).check()
  await form.getByRole('checkbox', { name: 'Central' }).check()
  await form.getByLabel('From date').fill(singaporeDate(0))
  await form.getByLabel('To date').fill(singaporeDate(14))
  await form.getByRole('button', { name: 'Search' }).click()

  await expect(resultTitles(page)).toHaveText([
    'Jazz Month at the Arts House',
    'Marina Jazz Nights',
    'Jazz Brunch on the Lawn',
  ])
})

test('[AC-04] a search with no matches keeps the criteria and can be cleared', async ({ page }) => {
  await page.goto('/events?q=zzzz-no-such-event&region=WEST')

  await expect(page.getByRole('heading', { name: 'No events found' })).toBeVisible()
  await expect(results(page).getByRole('status')).toHaveText('0 events found')
  const form = filterForm(page)
  await expect(form.getByRole('searchbox', { name: 'Keyword' })).toHaveValue('zzzz-no-such-event')
  await expect(form.getByRole('checkbox', { name: 'West' })).toBeChecked()
  await expect(page.getByRole('link', { name: 'Remove filter: West' })).toBeVisible()

  await page.getByRole('link', { name: 'Clear all', exact: true }).click()

  await expect(page).toHaveURL('/events')
  await expect(form.getByRole('searchbox', { name: 'Keyword' })).toHaveValue('')
  await expect(form.getByRole('checkbox', { name: 'West' })).not.toBeChecked()
  await expect(resultTitles(page)).toHaveCount(12)
})

test('[AC-15] an ended event is out of discovery but its link shows it has ended', async ({
  page,
}) => {
  await page.goto('/events?q=Spring+Strings+Recital')
  await expect(page.getByRole('heading', { name: 'No events found' })).toBeVisible()

  await page.goto('/events/spring-strings-recital')

  await expect(
    page.getByRole('heading', { level: 1, name: 'Spring Strings Recital' }),
  ).toBeVisible()
  await expect(page.getByText('Event Ended')).toBeVisible()
})

test('[FR-DET-07] hidden and unknown events look the same', async ({ page, request }) => {
  for (const slug of ['hidden-rooftop-jazz', 'suspended-organiser-showcase', 'no-such-event']) {
    const response = await request.get(`/api/events/${slug}`)
    expect(response.status()).toBe(404)

    await page.goto(`/events/${slug}`)
    await expect(page.getByRole('heading', { level: 1, name: 'Page not found' })).toBeVisible()
  }
})

// Partial: covers the pages built so far. M8 sweeps every page.
test('[AC-22] discovery pages offer no booking, payment, prices or external links', async ({
  page,
}) => {
  const paths = [
    '/',
    '/events',
    '/events?page=2',
    '/events/marina-jazz-nights',
    '/events/jazz-month-at-the-arts-house',
    '/events/spring-strings-recital',
  ]
  const commerce = /\b(buy|book(ing)? now|book tickets?|tickets?|checkout|pay(ment)?|subscribe)\b/i

  for (const path of paths) {
    await page.goto(path)
    await expect(page.getByRole('heading', { level: 1 })).toBeVisible()
    const main = page.getByRole('main')

    await expect(main.getByRole('button', { name: commerce })).toHaveCount(0)
    await expect(main.getByRole('link', { name: commerce })).toHaveCount(0)
    expect(await main.innerText()).not.toMatch(/(\$|\bSGD\b)\s?\d|\bprice/i)
    const targets = await page
      .locator('a[href]')
      .evaluateAll((links) => links.map((link) => link.getAttribute('href')!))
    // The only non-relative link is the support address in the footer.
    expect(targets.filter((href) => !href.startsWith('/') && !href.startsWith('#'))).toEqual([
      'mailto:support@example.com',
    ])
  }
})
