import { afterEach, describe, expect, it, vi } from 'vitest'
import { ApiError, apiFetch } from './client.ts'

function stubFetch(response: Response) {
  const fetchMock = vi.fn<typeof fetch>().mockResolvedValue(response)
  vi.stubGlobal('fetch', fetchMock)
  return fetchMock
}

afterEach(() => {
  vi.unstubAllGlobals()
  document.cookie = 'XSRF-TOKEN=; max-age=0'
})

describe('apiFetch', () => {
  it('returns the parsed JSON body', async () => {
    stubFetch(Response.json([{ key: 'concert' }]))

    await expect(apiFetch('/api/categories')).resolves.toEqual([{ key: 'concert' }])
  })

  it('returns undefined for an empty response', async () => {
    stubFetch(new Response(null, { status: 204 }))

    await expect(apiFetch('/api/thing', { method: 'DELETE' })).resolves.toBeUndefined()
  })

  it('sends JSON with the CSRF header on writes', async () => {
    document.cookie = 'XSRF-TOKEN=token-123'
    const fetchMock = stubFetch(Response.json({}))

    await apiFetch('/api/thing', { method: 'POST', body: { title: 'Show' } })

    expect(fetchMock).toHaveBeenCalledWith(
      '/api/thing',
      expect.objectContaining({
        body: '{"title":"Show"}',
        headers: expect.objectContaining({
          'Content-Type': 'application/json',
          'X-XSRF-TOKEN': 'token-123',
        }),
      }),
    )
  })

  it('leaves the CSRF header off reads', async () => {
    document.cookie = 'XSRF-TOKEN=token-123'
    const fetchMock = stubFetch(Response.json({}))

    await apiFetch('/api/thing')

    expect(fetchMock.mock.calls[0][1]?.headers).not.toHaveProperty('X-XSRF-TOKEN')
  })

  it('throws ApiError with the field errors of a problem response', async () => {
    stubFetch(
      new Response(
        JSON.stringify({
          status: 400,
          detail: 'Some fields are invalid.',
          errors: [{ field: 'title', message: 'Enter a title.' }],
        }),
        { status: 400, headers: { 'Content-Type': 'application/problem+json' } },
      ),
    )

    const error = await apiFetch('/api/thing').catch((thrown: unknown) => thrown)

    expect(error).toBeInstanceOf(ApiError)
    expect(error).toMatchObject({
      status: 400,
      message: 'Some fields are invalid.',
      fieldErrors: [{ field: 'title', message: 'Enter a title.' }],
    })
  })

  it('still reports the status when the error body is not JSON', async () => {
    stubFetch(new Response('Bad gateway', { status: 502 }))

    await expect(apiFetch('/api/thing')).rejects.toMatchObject({ status: 502 })
  })
})
