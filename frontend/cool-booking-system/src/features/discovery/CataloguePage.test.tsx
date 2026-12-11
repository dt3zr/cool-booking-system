import { screen, waitFor, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { problem, results, stubApi, summary } from '../../test/api.ts'
import { renderAt } from '../../test/render.tsx'

afterEach(() => vi.unstubAllGlobals())

const keyword = () => screen.getByRole('searchbox', { name: 'Keyword' })
const checkbox = (name: string) => screen.getByRole('checkbox', { name })

describe('catalogue', () => {
  it('[FR-CAT-15] restores the form from the URL and sends it to the API', async () => {
    const api = stubApi()

    renderAt('/events?q=jazz&category=concert&category=comedy&region=EAST&from=2027-01-01&sort=recent')

    expect(await screen.findByText('1 event found')).toBeInTheDocument()
    expect(keyword()).toHaveValue('jazz')
    expect(checkbox('Concert')).toBeChecked()
    expect(checkbox('Comedy')).toBeChecked()
    expect(checkbox('East')).toBeChecked()
    expect(checkbox('West')).not.toBeChecked()
    expect(screen.getByLabelText('From date')).toHaveValue('2027-01-01')
    expect(screen.getByRole('combobox', { name: 'Sort by' })).toHaveValue('recent')
    expect(api.mock.calls.map(([url]) => String(url))).toContain(
      '/api/events?q=jazz&category=concert&category=comedy&region=EAST&from=2027-01-01&sort=recent',
    )
  })

  it('puts a submitted search in the URL', async () => {
    stubApi()
    const user = userEvent.setup()
    const router = renderAt('/events?page=2')
    await screen.findByRole('heading', { name: 'Events' })

    await user.type(keyword(), 'jazz')
    await user.click(checkbox('Concert'))
    await user.click(checkbox('North-East'))
    await user.click(
      within(screen.getByRole('search', { name: 'Search and filter events' })).getByRole('button', {
        name: 'Search',
      }),
    )

    await waitFor(() =>
      expect(router.state.location.search).toBe('?q=jazz&category=concert&region=NORTH_EAST'),
    )
  })

  it('[FR-CAT-08] removes one filter, leaving the others', async () => {
    stubApi()
    const user = userEvent.setup()
    const router = renderAt('/events?q=jazz&category=concert&region=EAST')

    await user.click(await screen.findByRole('link', { name: 'Remove filter: Concert' }))

    await waitFor(() => expect(router.state.location.search).toBe('?q=jazz&region=EAST'))
    await waitFor(() => expect(checkbox('Concert')).not.toBeChecked())
    expect(checkbox('East')).toBeChecked()
    expect(keyword()).toHaveValue('jazz')
  })

  it('[FR-CAT-12] keeps the criteria on an empty result and clears them all', async () => {
    stubApi({
      '/api/events': (url: URL) => results(url.search === '' ? [summary()] : []),
    })
    const user = userEvent.setup()
    const router = renderAt('/events?q=zzz&region=WEST')

    expect(await screen.findByRole('heading', { name: 'No events found' })).toBeInTheDocument()
    expect(screen.getByText('0 events found')).toBeInTheDocument()
    expect(keyword()).toHaveValue('zzz')
    expect(screen.getByRole('link', { name: 'Remove filter: Keyword: zzz' })).toBeInTheDocument()

    await user.click(screen.getByRole('link', { name: 'Clear all' }))

    expect(await screen.findByRole('link', { name: 'Marina Jazz Nights' })).toBeInTheDocument()
    expect(router.state.location.search).toBe('')
    await waitFor(() => expect(keyword()).toHaveValue(''))
    expect(checkbox('West')).not.toBeChecked()
  })

  it('changes the sort order from the first page', async () => {
    stubApi()
    const user = userEvent.setup()
    const router = renderAt('/events?q=jazz&page=2')

    await user.selectOptions(
      await screen.findByRole('combobox', { name: 'Sort by' }),
      'Recently published',
    )

    await waitFor(() => expect(router.state.location.search).toBe('?q=jazz&sort=recent'))
  })

  it('[FR-CAT-10] links between pages', async () => {
    stubApi({ '/api/events': results([summary()], { page: 2, total: 30 }) })

    renderAt('/events?q=jazz&page=2')

    expect(await screen.findByText('Page 2 of 3')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Previous page' })).toHaveAttribute(
      'href',
      '/events?q=jazz',
    )
    expect(screen.getByRole('link', { name: 'Next page' })).toHaveAttribute(
      'href',
      '/events?q=jazz&page=3',
    )
  })

  it('identifies an invalid date range on the field', async () => {
    const message = "The end date can't be before the start date."
    stubApi({ '/api/events': problem(400, { errors: [{ field: 'to', message }] }) })

    renderAt('/events?from=2027-02-01&to=2027-01-01')

    expect(await screen.findByRole('alert')).toHaveTextContent(message)
    const to = screen.getByLabelText('To date')
    expect(to).toHaveAttribute('aria-invalid', 'true')
    expect(to).toHaveAccessibleDescription(`Error: ${message}`)
    expect(to).toHaveValue('2027-01-01')
  })

  it('offers a retry when the search fails', async () => {
    let failing = true
    stubApi({ '/api/events': () => (failing ? problem(500) : results([summary()])) })
    const user = userEvent.setup()
    renderAt('/events')

    expect(
      await screen.findByRole('heading', { name: 'Something went wrong' }),
    ).toBeInTheDocument()
    failing = false
    await user.click(screen.getByRole('button', { name: 'Try again' }))

    expect(await screen.findByText('1 event found')).toBeInTheDocument()
  })
})
