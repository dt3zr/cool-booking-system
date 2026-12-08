# Cool Booking System Phase 1 technical requirements

**Status** 0.3 Draft for implementation planning  
**Product baseline** [Phase 1 SRS v1.2 draft](cool-booking-system-srs.md)

This document translates the SRS into engineering requirements for event discovery, event publishing, account self-service and operator moderation. The SRS defines product behaviour, priorities and acceptance criteria. Technical requirement IDs in this document extend the SRS traceability chain. Ticketing, inventory, reservations, checkout and payments are Phase 2 scope.

## Revision history

| Version | Date | Summary |
| --- | --- | --- |
| 0.1 Draft | 8 December 2026 | Initial architecture, technical requirements, verification approach and open decisions. |
| 0.2 Draft | 8 December 2026 | Added the installation and dependency inventory and introduced revision tracking. |
| 0.3 Draft | 8 December 2026 | Review against SRS v1.1 resolved: pure SPA delivery with recorded SEO deviations; idempotency and optimistic locking; security headers; password, token and session baselines; Google terms interstitial and re-authentication; in-memory rate limiting; URL ban and sanitisation on every save; slug algorithm; plain-text search column; category seeding; cover renditions, caching, metadata stripping and backup; operator provisioning; OQ-11 and OQ-16 decided; Testcontainers, MinIO and Mailpit; SRS coverage note. Baseline moved to SRS v1.2. |

## 1. Application architecture

| Area | Phase 1 baseline |
| --- | --- |
| Web application | Keep the React and TypeScript application in [frontend/cool-booking-system](../../frontend/cool-booking-system/package.json), built with Vite and pnpm. Use React Router, native `fetch`, and application CSS. Share navigation, event cards, and event details between applicable pages. Deliver it as a pure client-side single-page application: every browser route receives `index.html` and the client renders the page. |
| API service | Keep the Java 21 and Spring Boot MVC service in [backend/cbsapiservice](../../backend/cbsapiservice/pom.xml). Use the Maven Wrapper, Spring Data JDBC, Bean Validation and a server-side HTML sanitizer. |
| Data | Use PostgreSQL with the JDBC driver and Flyway migrations. Store accounts, operator identities, sessions, events, cover metadata, reports and audit records in PostgreSQL. |
| Identity | Use Spring Security, its OAuth2 client for Google OpenID Connect, and Spring Session JDBC for revocable server-side sessions. |
| Media | Use private Cloudflare R2 Standard buckets with an Asia-Pacific location hint. Access R2 from Java using its S3-compatible API. |
| Notifications and abuse controls | Use Spring Boot Mail with a transactional SMTP service. Validate Cloudflare Turnstile tokens in the API for listing reports. Enforce application-side rate limits. |
| Production topology | Serve the Vite build and `/api` through one Spring Boot instance under one HTTPS origin, backed by PostgreSQL. Hosting provider selection remains open. |
| Local development and tests | Run PostgreSQL, MinIO (an S3-compatible stand-in for R2) and Mailpit (an SMTP capture server) in containers for local development and browser tests. Spring Boot tests start PostgreSQL through Testcontainers. |
| Verification | Run ESLint and the TypeScript build, Vitest with React Testing Library and jsdom, Playwright Test, and Spring Boot tests through Maven. Use SRS IDs and CI reports for traceability. |

Keep identity, event publishing, discovery, media, reporting and moderation as modules within the API service. PostgreSQL handles catalogue queries and sessions. Revisit a separate search engine, Redis or additional application instances when workload measurements justify them. SonarQube is optional for Phase 1. Consider it if the team needs shared static analysis, coverage trends or a pull-request quality gate.

## 2. Web and API requirements

| ID | Technical requirement | SRS reference |
| --- | --- | --- |
| TR-01 | Provide distinct routes for discovery, account and owner workflows, and the operator console. Public event pages use stable slugs. Owner routes use the internal event ID. Catalogue controls maintain the query, filters, sort order and page as appropriate. | §5, FR-CAT-14–15, BR-17 |
| TR-02 | Expose JSON APIs for public event reads, account and session operations, owner event management, and operator actions. Use multipart uploads for cover media. Return consistent field-level validation feedback, safe error responses and bounded lists. Maintain an OpenAPI description alongside the implemented API. Draft creation and Publish accept a client-generated `Idempotency-Key`; a repeated key returns the original outcome instead of repeating the operation. Event updates use optimistic locking with a version column and return a conflict response for stale writes. | §6, §9.2, §12, FR-CRT-12, NFR-PERF-04, NFR-REL-04 |
| TR-03 | Represent event covers, form errors, focus, loading, empty and success states accessibly on desktop and mobile. The 16:9 cropper shall be usable as part of the keyboard-accessible event creation flow. Use the same event presentation in preview and public details where practical and identify previews clearly. | FR-CRT-06, FR-CRT-08–09, NFR-UX-01–06, NFR-COMP-01–02 |
| TR-04 | Protect private API and media requests on the server. Send `X-Robots-Tag: noindex` on responses under `/my-events`, `/account`, `/ops`, the sign-in, registration, verification and password recovery routes, and `/api`, and keep those routes out of discovery mechanisms. The public event API returns the same 404 response for unknown, draft, withdrawn and hidden slugs; the client renders one shared not-found view carrying `<meta name="robots" content="noindex">`. Send a Content Security Policy that permits the Turnstile origin, `frame-ancestors 'none'`, `X-Content-Type-Options: nosniff` and a restrictive `Referrer-Policy`. Because the application is a pure SPA, per-event server-rendered metadata and a sitemap are not provided at launch and are recorded as deviations from the SRS Should requirements (§9). | FR-DET-07, NFR-SEC-03–04, NFR-SEO-01–03 |

## 3. Identity and abuse controls

| ID | Technical requirement | SRS reference |
| --- | --- | --- |
| TR-05 | Store normalised, unique email addresses and salted adaptive password hashes. Use Argon2id through Spring Security's `DelegatingPasswordEncoder`. Require at least 12 characters for user passwords and at least 15 for operator passwords, allow up to 128, apply no composition rules, and reject passwords found in a bundled list of common or breached passwords. Keep password registrations pending until verification. Use expiring, single-use tokens for emailed verification (default 24 hours) and password reset (default 1 hour). Require terms acknowledgement for new accounts and use responses that protect account existence. | FR-AUTH-02–04, FR-AUTH-08, FR-AUTH-10–12, FR-OPS-10 |
| TR-06 | Validate Google OIDC state, nonce, signature, issuer, audience and the verified-email claim. Link verified Google identities to matching active accounts. Replace a matching pending registration according to the SRS and discard its unverified password. Deny sign-in and linking when the matching account is suspended. When no account matches, keep the verified identity in the pre-authentication session and show a terms acknowledgement step; create the account only after acceptance, and create nothing if the step is abandoned. A deleted account's email address is anonymised, so the address may register a new, unrelated account. Restrict post-authentication redirects to safe internal destinations. | FR-AUTH-04, FR-AUTH-06, FR-AUTH-11, FR-AUTH-13–14, FR-AUTH-18, BR-24, NFR-SEC-10 |
| TR-07 | Use secure, HTTP-only cookies and enforce CSRF protection for session-authenticated writes. Use the internal user ID, not the email address, as the session principal so sessions can be found for revocation after anonymisation. Give operators a separate sign-in and session context with independently provisioned credentials, served through a separate security filter chain and session cookie for `/ops` and `/api/ops`. Check the current identity, account status and resource permission for protected requests. Expire user sessions after 30 minutes idle or 7 days absolute and operator sessions after 15 minutes idle or 8 hours absolute, all configurable. Revoke sessions on sign-out, suspension and account deletion as applicable. | FR-AUTH-05, FR-AUTH-07, FR-AUTH-09, FR-AUTH-17–18, FR-OPS-07, FR-OPS-09–10, NFR-SEC-02–04, NFR-SEC-09 |
| TR-08 | Apply configurable rate limits to registration, user and operator sign-in, verification resend, password recovery, publication, reports and search. Apply per-account publication limits and per-IP report limits. Implement limits with in-memory Bucket4j buckets keyed by account or client IP. Counters reset on restart, which is acceptable for the single-instance topology; move to a shared store before adding instances. Verify each Turnstile token server-side before accepting a report. | FR-CRT-19, FR-OPS-05, FR-OPS-10, NFR-SEC-06 |

## 4. Event persistence, publishing and discovery

| ID | Technical requirement | SRS reference |
| --- | --- | --- |
| TR-09 | Give records stable IDs and enforce ownership and category integrity in the data model. Persist start and end as unambiguous instants and retain the event time zone. Interpret input, output and calendar-date filters in Asia/Singapore time. Require the end to be strictly later than the start. | BR-03, BR-08, BR-15, BR-25, DR-01–04 |
| TR-10 | Represent Draft and Published as lifecycle states. Track operator hides and suspension hides independently. Derive Upcoming, Ongoing and Ended from the event interval. Keep eligible ended listings available by their public URL and omit them from discovery. Apply the SRS restrictions to edits, withdrawal, republication and deletion. Owners may edit an operator-hidden event under the usual rules, and the hide remains until an operator lifts it (OQ-16). | FR-MGT-01–07, FR-MGT-09–12, BR-09–11, BR-16, BR-19, BR-21, BR-23, DR-12 |
| TR-11 | Assign ownership from the session and enforce event permissions at the API boundary. Allow incomplete drafts under draft validation rules. On every save, whether draft or published, sanitise the description against the SRS formatting allow-list and reject URLs, web addresses and domain names in all free-text fields with field-level errors. Present Publish from preview after saving current draft changes. Validate lifecycle state, publication fields, end time, acknowledgement, visibility rules and ownership again on the server. Validate published edits before committing them. | FR-CRT-01–08, FR-CRT-15–18, FR-MGT-02–03, FR-MGT-08, BR-03, BR-06–07, BR-22 |
| TR-12 | Allocate and enforce a unique, immutable slug and a first-publication timestamp on first publication. Generate the slug by normalising the title to lowercase ASCII words joined by hyphens, then append `-2`, `-3` and so on to resolve collisions, with a unique index as the final guard. Preserve both on edit and republication. Make state changes and related audit writes transactional. Handle concurrent updates and repeated submissions so they cannot create duplicate drafts or duplicate publications. | FR-CRT-10–12, FR-OPS-03, BR-12, BR-17–18, DR-06, DR-11, NFR-REL-02–04 |
| TR-13 | Use parameterized PostgreSQL queries with case-insensitive matching over the SRS fields. Combine filter groups with AND and selections within each group with OR. Match events by overlap with the selected Singapore calendar range. Return the matching count, bounded pages and deterministic ordering, with event ID as the tie-breaker. Use the SRS ordering for the catalogue, featured events and the recently published collection. Search the description through a plain-text copy derived on every save, never the stored HTML, and match category labels through the category table. Select related events by category from the same eligible set. | FR-HOME-02–03, FR-HOME-09, FR-HOME-11, FR-CAT-01–13, FR-CAT-16, FR-DET-10, BR-15, BR-18, BR-20, NFR-PERF-04 |
| TR-14 | Use shared server-side visibility rules for discovery, event details and media. Expose public fields through explicit response models. Reject unauthorised, hidden or withdrawn public lookups with the same public not-found behaviour used for unknown events. Read current visibility from PostgreSQL and keep visibility-sensitive responses uncached at launch. | FR-DET-05–07, FR-MGT-06, BR-09–11, DR-08, NFR-PERF-03 |

For search, start with escaped, case-insensitive substring matching using `ILIKE` and appropriate indexes for filters and sorting. Evaluate `pg_trgm` if measurements warrant it. Search tokenisation beyond the baseline and fuzzy matching remain under OQ-10.

Seed the controlled category taxonomy (SRS §7.4) through a Flyway migration with a label, key, display order and `active` flag. Inactive categories cannot be chosen for new or edited events, but existing events keep them and remain discoverable and filterable under them.

## 5. Cover image storage

| ID | Technical requirement | SRS reference |
| --- | --- | --- |
| TR-15 | Use one private R2 Standard bucket per deployed environment and keep credentials in the backend. Scope credentials to the required bucket and operations. Persist the event association, opaque object key, verified format, dimensions and accessibility metadata in PostgreSQL. Keep public bucket access disabled. | FR-CRT-15, DR-07–08, NFR-SEC-05, NFR-SEC-07 |
| TR-16 | Accept JPEG, PNG and WebP up to 5 MB. Verify actual image content, enforce a maximum decoded pixel count before full decoding, validate crop bounds and require a cropped region of at least 1200 × 675 pixels. Safely decode the upload, apply the 16:9 crop and re-encode card-sized and hero-sized renditions with all embedded metadata, including EXIF and location data, removed. Discard the original upload; re-cropping requires a new upload. Use a Java image library or codec that supports all three input formats. Require alternative text or an explicit decorative flag when a cover is supplied for publication. Support replacement and removal. | FR-CRT-09, FR-CRT-18, NFR-PERF-04, NFR-PRIV-01, NFR-SEC-05 |
| TR-17 | Stream covers through a same-origin API endpoint. Check public event visibility or authenticated owner/operator permissions on every request before fetching the object. Send `Cache-Control: public, max-age=30, must-revalidate` for covers of visible published events, which keeps cached copies within the 30-second propagation target, and `Cache-Control: no-store` for draft, hidden and other private covers. Public pages may show the approved fallback if artwork is unavailable. | FR-DET-04, FR-CARD-03, FR-CRT-15, BR-11, DR-07, NFR-PERF-01, NFR-PERF-03–04 |
| TR-18 | Finish uploading and validating a replacement before committing the new cover reference. Keep the previous cover usable if the update fails. Treat stored objects as immutable and write each upload under a new key. Delete unreferenced objects with retryable cleanup only after the database backup retention window has passed, so a restored database still finds its covers. Copy new objects daily to a separate backup bucket and include both buckets in the backup and restore procedure. | FR-CRT-09, FR-CRT-12, BR-24, DR-09, NFR-REL-02–04 |

R2's Asia-Pacific hint is best effort. Record it as a deployment preference and verify any future requirement for exact storage location before provisioning production storage. [R2 location hints](https://developers.cloudflare.com/r2/reference/data-location/) · [R2 S3 compatibility](https://developers.cloudflare.com/r2/api/s3/api/)

## 6. Moderation, account deletion and notifications

- **TR-19.** Persist listing reports, allow operators to review and resolve them with notes, and record required reasons for hides and suspensions. Store actor, action, target and time for audited changes. Reinstate accounts without lifting independent operator hides. Create the first operator account through a profile-gated Spring Boot command-line runner that takes its inputs from the environment or arguments. Existing operators create further operator accounts in the console, and each creation is audited. *(FR-OPS-01–09, BR-16, BR-23, NFR-SEC-08)*
- **TR-20.** Support display name and password management. Require re-authentication and explicit confirmation for account deletion. Accounts with a password re-authenticate with it. Google-only accounts re-authenticate through a fresh Google sign-in using `prompt=login` and `max_age`; accept it only when `auth_time` is recent and the subject matches the linked identity. Revoke sessions, immediately remove public access, delete never-published drafts and their media, and erase or anonymise personal data under the retention policy. Protect reporter email and private account data. *(FR-AUTH-15–18, BR-24, DR-09, DR-13, NFR-PRIV-01–06)*
- **TR-21.** Deliver verification, password recovery, link and password change notices, operator report notifications and owner hide notices. Record notifications alongside the transaction that requires them, then deliver after commit. Track delivery outcomes and retry recoverable failures. Keep credentials and sensitive token values out of logs. *(FR-AUTH-08, FR-AUTH-11, FR-AUTH-14, FR-MGT-12, FR-OPS-06, NFR-REL-05, NFR-SEC-07)*

## 7. Deployment and operations

- **TR-22.** Serve the production Vite build and API under one HTTPS origin. Set SPA fallback routing for browser routes while preserving API and asset status codes. Keep environment-specific credentials out of source control and separate production from local and test configuration. *(NFR-SEC-01, NFR-SEC-07, NFR-MNT-04)*
- **TR-23.** Measure propagation for publish, edit, withdraw and hide. Public origin access shall cease immediately on withdrawal or hiding, and public views, search and any public caches shall reflect the change within 30 seconds under normal operation. Measure the SRS Should targets, including LCP, catalogue latency, accessibility and monthly availability, using the agreed workload and environments. The single-instance topology means deployments cause brief downtime, so measure availability at the public boundary and record any deviation. *(NFR-PERF-01–05, NFR-REL-01, NFR-UX-03, §13.4)*
- **TR-24.** Document configuration, migrations, deploy and rollback steps, operator provisioning, backups and recovery. Test restoring PostgreSQL and linked cover objects against the SRS recovery targets of a 24-hour RPO and an 8-hour RTO. Monitor and alert on significant application, SMTP delivery and backup failures. *(NFR-REL-03, NFR-REL-05, NFR-MNT-04)*
- **TR-25.** Confirm the SRS launch requirements for privacy notices, terms, event content rules, data handling, retention and operator procedures before release. *(NFR-PRIV-03–06, DR-09, §13.4)*

## 8. Verification and traceability

Run the frontend lint and type-checked build, Vitest, Spring Boot tests and Playwright in CI as the suites are implemented. Use deterministic test data for PostgreSQL and isolated media and notification integrations. Spring Boot tests start PostgreSQL through Testcontainers. Playwright runs against MinIO and Mailpit and reads verification and password reset links from the Mailpit API. Check production integration configuration during pre-launch verification.

| Verification layer | Evidence |
| --- | --- |
| Vitest, React Testing Library and jsdom | Field feedback, filter state, loading and empty states, keyboard-operable controls and accessible names. Use Vitest Browser Mode only if isolated tests for the cropper or editor need browser APIs. |
| Spring Boot and JUnit | Query behaviour, persistence and concurrency, ownership, lifecycle and visibility, session revocation, malformed media, reports and audit records. Exercise PostgreSQL-backed behaviour against PostgreSQL. |
| Playwright | Full browser journeys through the running frontend and API. Cover public discovery, account flows, draft to preview to publication, private covers, withdrawal, reporting and moderation. Run Chromium in CI and exercise key journeys in Firefox and WebKit. |
| Release checks | Verify required browser versions and mobile devices, including real Safari. Record the browser and version, environment, result and release commit. Record operational, performance and accessibility checks under their SRS IDs. |

Use acceptance scenario IDs in end-to-end test names and SRS requirement or business rule IDs in targeted tests. For example, `[AC-11] Owner publishes from preview and sees the listing in the catalogue`. Track each scenario from `AC-01` through `AC-27` in an acceptance matrix with its expected checks, automated tests or manual checks, and evidence. Include applicable technical requirements from this document. Use multiple checks when a scenario spans layers, such as `AC-12` for protected preview, draft cover and write requests.

Archive the Playwright HTML report and machine-readable test results in CI by commit. A scenario passes when all required checks pass. Link release evidence to the acceptance matrix and record any SRS Should items deferred or accepted as deviations. [SRS acceptance and traceability](cool-booking-system-srs.md#13-acceptance-criteria-and-traceability)

### 8.1 SRS coverage note

The technical requirements above cite the SRS IDs whose implementation they constrain. The following SRS groups are mainly presentation or process requirements without a dedicated technical requirement. They are covered as shown.

| SRS requirements | Covered by |
| --- | --- |
| FR-NAV-01–08, FR-HOME-01, FR-HOME-04–08, FR-HOME-10 | TR-01 and TR-03 for routes and states; Vitest and Playwright under AC-01 and AC-05. |
| FR-CARD-01–04, FR-DET-01–04, FR-DET-08–09, FR-DET-12 | TR-03, TR-14 and TR-17 for shared presentation, public fields and covers; Vitest and Playwright under AC-02, AC-17 and AC-22. |
| FR-DET-11, NFR-SEO-01, NFR-SEO-03 | TR-04 records these Should items as deviations for the pure SPA (§9). |
| FR-AUTH-01, FR-AUTH-05, FR-AUTH-15–16 | TR-05, TR-07 and TR-20; Playwright under AC-05, AC-06 and AC-20. |
| NFR-COMP-03–04 | TR-09 for SGT handling; English-only content is checked in release review. |
| NFR-MNT-01–05 | §1 module boundaries and shared components, §8 automated suites, TR-24 documentation, and TR-09 and TR-12 for the event identity and schedule model. |
| NFR-REL-01 | TR-23 measurement and deviation recording. |

## 9. Open decisions

| Decision | Required resolution |
| --- | --- |
| Hosting and operational services (OQ-14) | Select a production host, a PostgreSQL deployment, backup and monitoring services, and a CI runner that support the HTTPS topology, recovery objectives and browser test jobs. |
| Transactional email (OQ-14) | Select an SMTP provider and configure a sender domain and delivery failure notifications for all required account and moderation messages. |
| Deployment geography and usage (OQ-14) | Confirm the production deployment locations and expected request and storage volumes. Review whether the R2 APAC location hint meets any storage location requirements and whether usage fits the selected budget. |
| Search (OQ-10) | Confirm any additional tokenisation and matching behaviour. |
| Editor, cropper and codec | Select the rich-text editor, cropper and Java image codec during implementation. Minimum artwork dimensions are decided (OQ-11, 1200 × 675). |
| Operations and targets (OQ-12, OQ-13) | Agree on report response expectations, staffing, the launch workload and how to measure or accept deviations from Should targets. |
| Public metadata and sitemap | Revisit server-provided per-event metadata and a visibility-aware sitemap (FR-DET-11, NFR-SEO-01, NFR-SEO-03), currently deviations for the pure SPA. |
| Data retention (OQ-17) | Define retention, deletion and backup handling for accounts, reports, artwork and anonymised records before launch. |
| Abuse limits (OQ-18) | Set endpoint thresholds, windows and the trusted request source used for per-IP enforcement. |
| URL detection (OQ-19) | Define which URL and domain formats are rejected, and agree on examples that balance detection and false positives. |

## 10. Installation and dependency inventory

This inventory lists direct dependencies, toolchains and external services for Phase 1. **Declared** entries are already configured in the repository. **Add** entries are planned dependencies. **Candidate** entries identify packages to verify during implementation before pinning versions. **Optional** entries apply only to the use case shown. pnpm and Maven resolve transitive dependencies.

### 10.1 Toolchains and external services

| Install or provision | Where | Requirement |
| --- | --- | --- |
| Node.js and pnpm | Frontend development and CI | Use a supported Node.js LTS release compatible with the locked Vite, ESLint, Vitest and jsdom versions. Use the same Node.js and pnpm versions locally and in CI. Run `pnpm install --frozen-lockfile` from `frontend/cool-booking-system` for the declared packages. |
| JDK 21 and Maven Wrapper | Backend development and CI | Install JDK 21 and run the checked-in `mvnw.cmd` on Windows or `./mvnw` on Unix-like systems from `backend/cbsapiservice`. The wrapper provisions the configured Maven distribution. |
| PostgreSQL | Local development, integration tests and production | Provision separate databases or instances for each environment. Use a container locally, Testcontainers in Spring Boot tests and a managed instance in deployed environments. |
| Docker or a compatible container runtime | Local development and CI | Required by Testcontainers and to run PostgreSQL, MinIO and Mailpit locally and for Playwright jobs. |
| MinIO and Mailpit container images | Local development and CI | MinIO provides an S3-compatible substitute for R2. Mailpit captures outgoing email and exposes an API for Playwright. Pin image versions. |
| Playwright browser binaries | Frontend development and CI | After adding `@playwright/test`, run `pnpm exec playwright install chromium firefox webkit`. Install the corresponding operating-system dependencies on CI runners. Use real Safari and mobile browsers for release checks as specified in §8. |
| Cloudflare R2 Standard | Deployed environments | Provision a private bucket per environment with the Asia-Pacific location hint. Configure bucket-scoped credentials in Spring Boot. |
| Google OpenID Connect and Cloudflare Turnstile | Deployed environments | Register the Google client and redirect URIs. Configure a Turnstile site key for the browser and a verification secret for Spring Boot. |
| Transactional SMTP, HTTPS hosting, monitoring and backups | Deployed environments | Provision services that meet §7. Provider selections are tracked in §9. |

Toolchain references. [Vite runtime requirements](https://vite.dev/guide/) · [Vitest runtime requirements](https://vitest.dev/guide/) · [Playwright browser installation](https://playwright.dev/docs/browsers)

### 10.2 Frontend packages

Manage these in [frontend package.json](../../frontend/cool-booking-system/package.json). Commit the pnpm lockfile when adding packages.

| Status | Scope | Direct packages | Purpose |
| --- | --- | --- | --- |
| Declared | Runtime | `react`, `react-dom` | React rendering. |
| Declared | Development | `vite`, `@vitejs/plugin-react`, `typescript`, `@types/node`, `@types/react`, `@types/react-dom` | Frontend build, type checks and type declarations. |
| Declared | Development | `@babel/core`, `@types/babel__core`, `@rolldown/plugin-babel`, `babel-plugin-react-compiler`, `@vitejs/devtools`, `@vitejs/devtools-rolldown`, `@vitejs/devtools-vite` | Existing compiler and Vite development tooling. |
| Declared | Development | `eslint`, `@eslint/js`, `eslint-plugin-react-hooks`, `eslint-plugin-react-refresh`, `globals`, `typescript-eslint` | Linting. |
| Add | Runtime | `react-router` | Routes for public, account, owner and operator pages. |
| Candidate | Runtime | `@tiptap/react`, `@tiptap/pm`, `@tiptap/starter-kit` | Rich-text editor. Configure an extension set consistent with the SRS formatting allow-list. |
| Candidate | Runtime | `react-easy-crop` | 16:9 crop selection. Verify keyboard access and usability before adoption. |
| Add | Development | `vitest`, `jsdom`, `@testing-library/react`, `@testing-library/dom`, `@testing-library/user-event`, `@testing-library/jest-dom` | Component tests, DOM assertions and user interactions. |
| Add | Development | `@playwright/test` | Browser acceptance tests against the application and API. |
| Optional | Development | `@vitest/browser-playwright` | Isolated real-browser tests for components that depend on browser APIs. |
| Optional | Development | `@vitest/coverage-v8` | Frontend code coverage in CI when coverage reporting is enabled. |

Native browser `fetch` handles API requests. Load Turnstile's hosted browser script on the report form. [React Router installation](https://reactrouter.com/start/declarative/installation) · [Tiptap React installation](https://tiptap.dev/docs/editor/getting-started/install/react) · [React Easy Crop](https://www.npmjs.com/package/react-easy-crop) · [React Testing Library setup](https://testing-library.com/docs/react-testing-library/setup/) · [Turnstile integration](https://developers.cloudflare.com/turnstile/get-started/)

### 10.3 Backend modules and dependencies

Manage these in the [backend Maven POM](../../backend/cbsapiservice/pom.xml). Starter artifact IDs in the table use the `org.springframework.boot` group. Use Spring Boot's dependency management for managed coordinates and explicitly pin compatible versions for the remaining dependencies.

| Status | Scope | Maven coordinates or module | Purpose |
| --- | --- | --- | --- |
| Declared | Build | `spring-boot-starter-parent`, `spring-boot-maven-plugin`, `org.apache.maven.plugins:maven-compiler-plugin` | Spring Boot dependency and plugin management, packaging and Java compilation. |
| Declared | Application | `spring-boot-starter-webmvc`, `spring-boot-starter-data-jdbc` | HTTP API and relational data access. |
| Declared | Application | `org.springdoc:springdoc-openapi-starter-webmvc-ui` | OpenAPI generation and documentation UI. |
| Declared | Optional development | `spring-boot-devtools`, `org.projectlombok:lombok` | Development reload and the existing compile-time annotation processor. |
| Declared | Test | `spring-boot-starter-data-jdbc-test`, `spring-boot-starter-webmvc-test` | Spring Boot and JUnit test infrastructure for the repository and HTTP layers. |
| Add | Application | `spring-boot-starter-validation` | Server-side Bean Validation. |
| Add | Application | `spring-boot-starter-security-oauth2-client`, `spring-boot-starter-session-jdbc` | Spring Security with Google OpenID Connect and PostgreSQL-backed sessions. |
| Add | Application | `org.postgresql:postgresql`, `spring-boot-starter-flyway`, `org.flywaydb:flyway-database-postgresql` | PostgreSQL driver and schema migrations. |
| Add | Application | `spring-boot-starter-mail` | Transactional SMTP delivery. |
| Add | Application | `software.amazon.awssdk:s3`, with `software.amazon.awssdk:bom` imported in dependency management | Java SDK v2 client for Cloudflare R2. |
| Candidate | Application | `com.googlecode.owasp-java-html-sanitizer:owasp-java-html-sanitizer` | Server-side allow-list sanitisation for event descriptions. |
| Candidate | Application | JDK `java.desktop` module and `com.twelvemonkeys.imageio:imageio-webp` | JDK ImageIO handles JPEG and PNG. The WebP plugin provides decoding. If selected, encode the card and hero renditions as JPEG or PNG, which also drops source metadata, and verify supported uploads against §5. |
| Candidate | Application | `com.bucket4j:bucket4j_jdk17-core` | In-memory rate limiting for TR-08. Verify the current artifact ID and Java 21 compatibility before pinning. |
| Add | Test | `spring-boot-starter-security-test` | Test helpers for authentication, CSRF and authorization checks. |
| Add | Test | `org.springframework.boot:spring-boot-testcontainers`, `org.testcontainers:postgresql` | PostgreSQL for Spring Boot integration tests. |
| Optional | Application | `spring-boot-starter-actuator` | Application health and metrics if used by the selected monitoring setup. |
| Optional | Build | `org.jacoco:jacoco-maven-plugin` | Backend code coverage in CI when coverage reporting is enabled. |
| Optional | Database | PostgreSQL `pg_trgm` extension | Trigram indexing if catalogue search measurements justify it. |

Configure JDBC session tables through Flyway. Use Spring's HTTP client for Turnstile Siteverify. Integration tests obtain PostgreSQL through Testcontainers. [Spring Boot managed dependencies](https://docs.spring.io/spring-boot/appendix/dependency-versions/coordinates.html) · [Flyway PostgreSQL integration](https://docs.spring.io/spring-boot/how-to/data-initialization.html#howto.data-initialization.migration-tool.flyway) · [Cloudflare R2 Java SDK example](https://developers.cloudflare.com/r2/examples/aws/aws-sdk-java/) · [OWASP HTML Sanitizer](https://github.com/OWASP/java-html-sanitizer/blob/main/docs/maven.md) · [TwelveMonkeys ImageIO formats](https://github.com/haraldk/TwelveMonkeys)
