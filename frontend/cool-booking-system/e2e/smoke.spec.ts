import { expect, test } from '@playwright/test'

test('[M0] the application shell loads without console errors', async ({ page }) => {
  // Includes Content Security Policy violations.
  const errors: string[] = []
  page.on('console', (message) => {
    if (message.type() === 'error') errors.push(message.text())
  })
  page.on('pageerror', (error) => errors.push(error.message))

  await page.goto('/')

  await expect(page.getByRole('link', { name: 'Cool Booking System' })).toBeVisible()
  await expect(page.getByRole('navigation', { name: 'Main' })).toBeVisible()
  await expect(
    page.getByRole('heading', { level: 1, name: 'Discover events in Singapore' }),
  ).toBeVisible()
  await expect(page.getByRole('contentinfo')).toBeVisible()
  expect(errors).toEqual([])
})

test('[M0] a deep link is served by the application', async ({ page }) => {
  await page.goto('/events/marina-jazz-nights')

  await expect(page.getByRole('heading', { level: 1, name: 'Marina Jazz Nights' })).toBeVisible()
})

test('[M0] the API returns the seeded categories', async ({ request }) => {
  const response = await request.get('/api/categories')

  expect(response.ok()).toBe(true)
  const categories = (await response.json()) as { label: string }[]
  expect(categories).toHaveLength(12)
  expect(categories[0].label).toBe('Concert')
})
