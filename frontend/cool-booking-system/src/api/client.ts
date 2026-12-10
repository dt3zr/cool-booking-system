/** One entry of the `errors` extension on a validation problem (TR-02). */
export interface FieldViolation {
  field: string | null
  message: string
}

/** RFC 9457 problem details, as returned by the API. */
export interface ProblemDetail {
  type?: string
  title?: string
  status: number
  detail?: string
  instance?: string
  errors?: FieldViolation[]
}

export class ApiError extends Error {
  readonly problem: ProblemDetail

  constructor(problem: ProblemDetail) {
    super(problem.detail ?? problem.title ?? `Request failed (${problem.status})`)
    this.name = 'ApiError'
    this.problem = problem
  }

  get status() {
    return this.problem.status
  }

  get fieldErrors(): FieldViolation[] {
    return this.problem.errors ?? []
  }
}

export interface ApiRequest extends Omit<RequestInit, 'body' | 'headers'> {
  /** Sent as JSON, except `FormData`, which is sent as multipart. */
  body?: unknown
  headers?: Record<string, string>
}

const SAFE_METHODS = new Set(['GET', 'HEAD', 'OPTIONS'])

// Spring Security's cookie-to-header CSRF names.
const CSRF_COOKIE = 'XSRF-TOKEN'
const CSRF_HEADER = 'X-XSRF-TOKEN'

function readCookie(name: string): string | undefined {
  const entry = document.cookie.split('; ').find((cookie) => cookie.startsWith(`${name}=`))
  return entry && decodeURIComponent(entry.slice(name.length + 1))
}

async function toProblem(response: Response): Promise<ProblemDetail> {
  const fallback = { status: response.status, title: response.statusText }
  if (!response.headers.get('Content-Type')?.includes('json')) {
    return fallback
  }
  try {
    return { ...fallback, ...((await response.json()) as Partial<ProblemDetail>) }
  } catch {
    return fallback
  }
}

/**
 * Calls the same-origin API. Resolves with the parsed JSON body, or `undefined`
 * when there is none, and rejects with `ApiError` for non-2xx responses.
 */
export async function apiFetch<T>(path: string, request: ApiRequest = {}): Promise<T> {
  const { body, headers: extraHeaders, method = 'GET', ...init } = request
  const headers: Record<string, string> = { Accept: 'application/json', ...extraHeaders }

  let payload: BodyInit | undefined
  if (body instanceof FormData) {
    payload = body
  } else if (body !== undefined) {
    headers['Content-Type'] = 'application/json'
    payload = JSON.stringify(body)
  }

  if (!SAFE_METHODS.has(method.toUpperCase())) {
    const token = readCookie(CSRF_COOKIE)
    if (token) {
      headers[CSRF_HEADER] = token
    }
  }

  const response = await fetch(path, {
    ...init,
    method,
    headers,
    body: payload,
    credentials: 'same-origin',
  })

  if (!response.ok) {
    throw new ApiError(await toProblem(response))
  }

  const text = await response.text()
  return (text ? JSON.parse(text) : undefined) as T
}
