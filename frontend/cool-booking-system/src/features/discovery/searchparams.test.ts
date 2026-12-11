import { describe, expect, it } from 'vitest'
import {
  activeFilters,
  cataloguePath,
  paramsFromForm,
  withoutFilter,
  withPage,
  withSort,
} from './searchparams.ts'

const params = (query: string) => new URLSearchParams(query)

describe('catalogue URL state', () => {
  it('builds parameters from the form, dropping blanks and the page but keeping the sort', () => {
    const form = new FormData()
    form.append('q', '  jazz ')
    form.append('category', 'concert')
    form.append('category', 'comedy')
    form.append('from', '')
    form.append('to', '2027-01-31')

    expect(paramsFromForm(form, params('page=3&sort=recent')).toString()).toBe(
      'q=jazz&category=concert&category=comedy&to=2027-01-31&sort=recent',
    )
  })

  it('removes one value of a filter and returns to the first page', () => {
    expect(
      withoutFilter(params('category=concert&category=comedy&page=2'), 'category', 'concert')
        .toString(),
    ).toBe('category=comedy')
  })

  it('keeps the default sort out of the URL', () => {
    expect(withSort(params('q=jazz&sort=recent&page=2'), 'date').toString()).toBe('q=jazz')
    expect(withSort(params('q=jazz'), 'recent').toString()).toBe('q=jazz&sort=recent')
  })

  it('keeps page 1 out of the URL', () => {
    expect(cataloguePath(withPage(params('page=2'), 1))).toBe('/events')
    expect(cataloguePath(withPage(params('q=jazz'), 2))).toBe('/events?q=jazz&page=2')
  })

  it('lists the filters but not the sort or page', () => {
    expect(activeFilters(params('sort=recent&page=2&region=EAST&q=jazz&to='))).toEqual([
      { key: 'q', value: 'jazz' },
      { key: 'region', value: 'EAST' },
    ])
  })
})
