/**
 * The catalogue's state lives in its URL (FR-CAT-14–15). These helpers derive new
 * URLs from it. Changing the criteria or the order returns to page 1.
 */
const FILTER_KEYS = ['q', 'category', 'region', 'from', 'to']

export function cataloguePath(params: URLSearchParams): string {
  const query = params.toString()
  return query ? `/events?${query}` : '/events'
}

/** The parameters for a submitted search form, leaving out blank fields. */
export function paramsFromForm(form: FormData, current: URLSearchParams): URLSearchParams {
  const params = new URLSearchParams()
  for (const key of FILTER_KEYS) {
    for (const value of form.getAll(key)) {
      const text = String(value).trim()
      if (text) params.append(key, text)
    }
  }
  const sort = current.get('sort')
  if (sort) params.set('sort', sort)
  return params
}

export function withoutFilter(current: URLSearchParams, key: string, value: string): URLSearchParams {
  const params = new URLSearchParams()
  for (const [name, existing] of current) {
    if (name !== 'page' && !(name === key && existing === value)) params.append(name, existing)
  }
  return params
}

export function withSort(current: URLSearchParams, sort: string): URLSearchParams {
  const params = new URLSearchParams(current)
  params.delete('page')
  // Date order is the default, so it stays out of the URL.
  if (sort === 'recent') params.set('sort', sort)
  else params.delete('sort')
  return params
}

export function withPage(current: URLSearchParams, page: number): URLSearchParams {
  const params = new URLSearchParams(current)
  if (page > 1) params.set('page', String(page))
  else params.delete('page')
  return params
}

/** The filters in effect, in the order of the form. */
export function activeFilters(params: URLSearchParams): { key: string; value: string }[] {
  return FILTER_KEYS.flatMap((key) =>
    params
      .getAll(key)
      .filter((value) => value.trim())
      .map((value) => ({ key, value })),
  )
}
