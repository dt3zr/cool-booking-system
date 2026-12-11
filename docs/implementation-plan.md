# Cool Booking System Phase 1 implementation plan

**Status** 0.2 Draft  
**Baselines** [SRS v1.2](requirements/cool-booking-system-srs.md) · [Technical requirements v0.3](requirements/cool-booking-system-technical-requirements.md)

This plan sequences Phase 1 delivery into milestones. Each milestone is a vertical slice: it delivers backend and frontend together and finishes when its acceptance scenarios pass in CI. The backend (`backend/cbsapiservice`) and frontend (`frontend/cool-booking-system`) start as generated scaffolds.

## Revision history

| Version | Date | Summary |
| --- | --- | --- |
| 0.1 Draft | 8 December 2026 | Initial milestone plan, ground rules and decision gates. |
| 0.2 Draft | 10 December 2026 | Added the search rate limit to M2 and raw HTML protection to M3. |

## Ground rules

- A milestone is done when the acceptance scenarios it lists pass in CI. End-to-end test names carry the scenario ID, for example `[AC-11]`, and targeted tests carry SRS IDs (TR §8).
- Open questions get configurable placeholders so they don't block work. Each must be decided before the milestone that needs it (see [Decision gates](#decision-gates)).
- Backend packages are organised by module under `com.coolbookingsystem.cbsapiservice`: `common`, `identity`, `events`, `discovery`, `media`, `reports`, `ops`, `notifications` and `audit` (NFR-MNT-01).
- Frontend folders under `src/`: `app` (router and shell), `features/*` (mirroring the backend modules), `components` (`EventCard`, `EventDetails` and form controls) and `api` (the fetch client).
- CI runs on GitHub Actions.

## M0 Foundation

No user features. This milestone sets up the repository, toolchain and delivery pipeline.

1. **Repository.** Initialise git and add a root `.gitignore` and a README with the run commands. Update `AGENTS.md` to say that Phase 1 covers event discovery and publishing, and that booking is Phase 2.
2. **Local stack.** Add a `compose.yaml` with PostgreSQL, MinIO (with a bucket-creation init step) and Mailpit. Pin image versions.
3. **Backend dependencies.** Add the TR §10.3 dependencies: validation, the PostgreSQL driver, Flyway with `flyway-database-postgresql`, security with the OAuth2 client, session JDBC, mail, the AWS SDK S3 client with its BOM, the OWASP HTML sanitizer, TwelveMonkeys WebP, Bucket4j, Testcontainers and security-test. Create `local`, `test` and `prod` profiles, with secrets supplied only through environment variables.
4. **Backend baseline.**
   - Flyway `V1` migration: the category table with the SRS §7.4 seed, and the Spring Session JDBC tables.
   - `ProblemDetail` error responses with a field-errors extension (TR-02).
   - OpenAPI description served under `/api/docs`.
   - A temporary security filter chain that permits all requests.
   - A security-headers filter: CSP, `nosniff`, `frame-ancestors 'none'` and `Referrer-Policy` (TR-04).
   - `GET /api/categories`.
   - A shared Testcontainers base class for integration tests.
5. **Frontend baseline.**
   - Add `react-router` and a route table for every SRS §5.2 route, using placeholder pages.
   - App shell with header and footer, plus a not-found page carrying `noindex`.
   - A fetch client that handles JSON, `ProblemDetail` errors and the CSRF header.
   - A Vite dev proxy for `/api`.
   - Vitest, React Testing Library and jsdom setup, and a Playwright configuration.
6. **Single-origin build (TR-22).** Add a Spring controller that serves the SPA `index.html` for browser routes outside `/api` and static assets. At packaging time, CI copies the Vite `dist` output into the backend's static resources.
7. **GitHub Actions.**
   - Frontend job: lint, type-checked build and Vitest.
   - Backend job: `./mvnw verify`, using Testcontainers.
   - End-to-end job: start the compose stack and the application, then run Playwright on Chromium. Upload the HTML report and the machine-readable results.
8. **Acceptance tracking.** Create `docs/acceptance-matrix.md` with one row per scenario, AC-01 to AC-27, and columns for required checks, automated tests, manual checks and evidence (TR §8).

**Exit criteria.** A smoke end-to-end test loads the shell, and `GET /api/categories` returns the seeded categories.

## M1 Public discovery

Read-only discovery over seeded data.

- **Schema.** A full `event` table with:
  - lifecycle status, operator hide (reason, operator and time) and suspension hide
  - a unique, nullable slug
  - first and last publication timestamps
  - start and end instants and a time-zone column
  - region
  - a plain-text copy of the description
  - a `version` column for optimistic locking
  - indexes for filters and sorting

  Add a minimal `user_account` table to own events. Seed demo events in the `local` profile only.
- **Visibility rules (TR-14).** Keep one shared definition of public eligibility: published, not hidden and, where the endpoint requires it, not ended.
- **APIs.**
  - Catalogue search (TR-13): escaped case-insensitive `ILIKE` keyword match, category and region filters, SGT calendar-date overlap, start-time and recently-published ordering with event ID as the tie-breaker, bounded pages and a total count.
  - Featured events ordered by BR-20.
  - The recently published collection.
  - Event details by slug, returning the same 404 for any slug that isn't publicly visible.
  - Related events in the same category.
- **UI.** Landing page sections, the catalogue with its search state in the URL (FR-CAT-14–15), shared `EventCard` and `EventDetails` components, fallback artwork, empty and error states, and the Happening now and Ended labels.
- **Tests.** PostgreSQL-backed query tests covering date-overlap and ordering edge cases.
- **Acceptance.** AC-01, AC-02 (without covers), AC-03, AC-04, AC-15 (public behaviour), AC-22 (partial).

## M2 Accounts and identity

- **Schema.** `user_account`, `sign_in_method`, single-use tokens and a notification outbox.
- **Spring Security.** A user filter chain with cookie-based CSRF protection. The session principal is the user ID. Sessions expire after 30 minutes idle or 7 days absolute. Account status is checked on every protected request.
- **Email and password flows.** Register (Pending verification), verify, resend verification, sign in, sign out, forgot password and reset password. Responses don't reveal whether an account exists. Passwords are hashed with Argon2id and must meet the 12-character minimum and breached-password check (TR-05).
- **Google OpenID Connect (TR-06).** Link to a matching Active account, replace a matching Pending registration, deny Suspended accounts, and show a terms step before creating a new account.
- **Redirects.** After sign-in, return only to safe internal destinations (FR-AUTH-06).
- **Notifications (TR-21).** Record notifications in the same transaction and deliver them after commit from a scheduled sender with retries. Messages: verification, password reset, sign-in method linked, and password changed or set.
- **Account settings.** Edit the display name, change or set a password, and view linked sign-in methods.
- **Abuse controls.** Bucket4j limits on registration, sign-in, verification resend and password recovery, with configurable placeholder values (OQ-18).
- **Search rate limit (NFR-SEC-06, TR-08).** A configurable per-IP Bucket4j limit on `GET /api/events`, the public search delivered in M1. Requests over the limit get a 429 `ProblemDetail`, and the catalogue tells the user to retry later.
- **Indexing.** The `X-Robots-Tag: noindex` filter for private routes.
- **Acceptance.** AC-05, AC-06, AC-07, AC-20, AC-25. Playwright reads emailed links from the Mailpit API. AC-07 runs against a test OIDC provider stub rather than Google.

## M3 Create, preview and publish

- **Server-side content checks.**
  - A description sanitiser using the OWASP allow-list, which also produces the plain-text search copy.
  - Raw HTML protection (TR-11). `EventDetails`, built in M1, renders the stored description as HTML, so every write path must sanitise it before storing it. The sanitiser lands before or with the first API that accepts a description. Tests confirm that scripts, event-handler attributes, links, images and embedded content never reach the database.
  - A URL and domain detector (OQ-19) applied to every free-text field on every save (TR-11).
  - Draft validation (title only) kept separate from publication validation (BR-06–08).
- **Event APIs.**
  - Create draft with an `Idempotency-Key` header.
  - Update with a version check, returning 409 for stale writes.
  - Owner read.
  - Idempotent publish, which assigns the slug and first and last publication timestamps (TR-12) and enforces the per-account publication limit.
- **Audit.** An audit table written in the same transaction as each state change (FR-OPS-03).
- **UI.**
  - Create and edit form with a Tiptap editor restricted to the allowed formatting.
  - Field-level errors and SGT date and time inputs.
  - Unsaved-changes warning.
  - Preview, which saves first and shows a preview banner and the Publish action.
  - Publication confirmation page.
- **Acceptance.** AC-08, AC-09, AC-10 (text fields), AC-11, AC-13, AC-24 (duplicate submissions and publication limit), AC-26.

## M4 Cover media

- **Storage.** An S3 client configured for MinIO locally and Cloudflare R2 in deployed environments. Every upload is written under a new, immutable key.
- **Image pipeline (TR-16).**
  - Verify the actual content type and enforce the 5 MB and decoded-pixel limits.
  - Validate a 16:9 crop of at least 1200 × 675 pixels.
  - Re-encode card and hero renditions with all metadata stripped, then discard the original.
- **Media records.** Alternative text or a decorative flag, plus replace and remove. A failed replacement leaves the previous cover in place (TR-18).
- **Cover endpoint (TR-17).** Check visibility and permissions on every request. Send `public, max-age=30, must-revalidate` for visible published covers and `no-store` for all others.
- **Cleanup.** A retryable job that deletes unreferenced objects only after the backup retention window.
- **UI.** A cropper (`react-easy-crop`, adopted only after a keyboard-access check), alternative text and decorative controls, and covers on cards and details pages.
- **Acceptance.** AC-02 (covers), AC-10 (images), AC-12 (draft media), AC-24 (invalid uploads).

## M5 Manage own events

- **My Events.** A list showing lifecycle, temporal and hidden status, a status filter, and actions offered according to BR-19 and BR-21.
- **Owner actions.**
  - Withdraw, which is audited and makes the public URL return not-found immediately.
  - Republish, which keeps the slug and first publication timestamp.
  - Delete a draft that has never been published.
  - Read-only handling for ended events.
- **Authorisation.** Tests confirm that every owner endpoint refuses access from other accounts (FR-MGT-08).
- **Acceptance.** AC-12, AC-14, AC-15 (owner behaviour), AC-16, AC-27.

## M6 Reporting and operator console

- **Operator identity.**
  - An `operator_account` table and a profile-gated command-line runner that creates the first operator.
  - A separate filter chain and session cookie for `/ops` and `/api/ops`.
  - Sessions expire after 15 minutes idle or 8 hours absolute.
  - Operator passwords need at least 15 characters, and sign-in is rate-limited.
- **Report listing form.** Turnstile verification (Cloudflare test keys in CI), a per-IP limit, report storage and email to operators.
- **Console.**
  - List and filter reports.
  - View a reported event, including non-public data.
  - Hide and unhide with a reason. The owner is emailed and My Events shows "Hidden by platform" with the reason.
  - Suspend and reinstate accounts with session revocation (BR-23).
  - Create further operator accounts.
  - Audit every action.
- **Acceptance.** AC-17, AC-18, AC-19.

## M7 Account deletion and privacy

- **Deletion.** Re-authenticate with the password or a fresh Google sign-in (`prompt=login` with an `auth_time` check). Then apply BR-24:
  - revoke sessions
  - hide the account's events
  - delete never-published drafts and their media
  - anonymise the email address and other personal data
  - anonymise audit records
- **Retention.** Scheduled jobs that apply the OQ-17 retention periods.
- **Legal pages.** `/privacy` and `/terms`, linked from the footer.
- **Acceptance.** AC-21.

## M8 Hardening and release

- **Performance.** Test with 10,000 seeded events and 100 concurrent browsing users (NFR-PERF-02, NFR-PERF-05). Measure LCP and the 30-second propagation target (TR-23).
- **Accessibility and compatibility.** Automated checks and a manual WCAG 2.2 AA review. Firefox and WebKit end-to-end runs, and release checks on real Safari and mobile devices.
- **Production readiness.**
  - Select hosting, PostgreSQL, SMTP and monitoring (OQ-14).
  - Write the deploy and rollback runbook.
  - Run a restore drill for PostgreSQL and both cover buckets against the 24-hour RPO and 8-hour RTO.
  - Set up monitoring and alerting.
- **Release.** Complete the acceptance matrix, document the Should deviations (public metadata and sitemap, availability), and confirm the SRS §13.4 release criteria.
- **Acceptance.** AC-22 (full sweep), AC-23.

## Decision gates

| Decision | Needed by |
| --- | --- |
| OQ-18 rate-limit values and the trusted client-IP source | M2, with placeholders allowed until M8 |
| Google OAuth client for local development | M2 |
| OQ-19 URL and domain detection rules | M3 |
| Editor, cropper and Java image codec confirmation | M3 and M4 |
| OQ-12 operator procedures | M6 |
| OQ-17 retention periods | M7 |
| OQ-10 search tokenisation (the `ILIKE` baseline applies until then) | M8 |
| OQ-13 targets, OQ-14 hosting, SMTP provider and CI runner | M8 |

## Acceptance scenario coverage

| Milestone | Scenarios |
| --- | --- |
| M1 | AC-01, AC-02, AC-03, AC-04, AC-15, AC-22 |
| M2 | AC-05, AC-06, AC-07, AC-20, AC-25 |
| M3 | AC-08, AC-09, AC-10, AC-11, AC-13, AC-24, AC-26 |
| M4 | AC-02, AC-10, AC-12, AC-24 |
| M5 | AC-12, AC-14, AC-15, AC-16, AC-27 |
| M6 | AC-17, AC-18, AC-19 |
| M7 | AC-21 |
| M8 | AC-22, AC-23 |
