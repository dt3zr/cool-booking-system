# Cool Booking System Phase 1 acceptance matrix

Tracks each [acceptance scenario](requirements/cool-booking-system-srs.md#131-high-level-acceptance-scenarios) (TR §8). The SRS wording is authoritative; "Required checks" is a summary.

A scenario passes when all its required checks pass. As tests are added, list them under **Automated tests**, using the scenario ID in end-to-end test names, for example `[AC-11]`. Under **Evidence**, link the CI run or release record and give the commit. Record deferred or accepted SRS Should items under [Deviations](#deviations).

| Scenario | Milestone | Required checks | Automated tests | Manual checks | Evidence | Status |
| --- | --- | --- | --- | --- | --- | --- |
| AC-01 | M1 | Home page sections, hero order (BR-20), navigation, footer and empty fallback. *Layers: API query, component, end-to-end.* | `EventVisibilityApiTests`, `HomePage.test.tsx`, `discovery.spec.ts` `[AC-01]` | Screenshots at 1280 and 375 px | Local run, 10 December 2026, uncommitted M1 changes on f2bb65d. No CI run yet. | Passes locally |
| AC-02 | M1, M4 | Card to details without sign-in; public fields; cover or fallback; link back. *Layers: Component, end-to-end.* | `EventVisibilityApiTests`, `EventCard.test.tsx`, `EventDetails.test.tsx`, `EventDetailsPage.test.tsx`, `discovery.spec.ts` `[AC-02]` | Screenshots at 1280 and 375 px | Local run, 10 December 2026, uncommitted M1 changes on f2bb65d. No CI run yet. | Partial: passes locally with fallback artwork; covers are M4 |
| AC-03 | M1 | Keyword, category, region and date search; count; both sort orders. *Layers: API query, component, end-to-end.* | `EventSearchApiTests`, `CataloguePage.test.tsx`, `searchparams.test.ts`, `discovery.spec.ts` `[AC-03]` | Screenshots at 1280 and 375 px | Local run, 10 December 2026, uncommitted M1 changes on f2bb65d. No CI run yet. | Passes locally |
| AC-04 | M1 | Empty search state keeps criteria; clear-all. *Layers: Component, end-to-end.* | `CataloguePage.test.tsx`, `discovery.spec.ts` `[AC-04]` |  | Local run, 10 December 2026, uncommitted M1 changes on f2bb65d. No CI run yet. | Passes locally |
| AC-05 | M2 | Create Event requires sign-in and returns to the creation page. *Layers: Security, end-to-end.* | | | | Not started |
| AC-06 | M2 | Pending registration, email verification, hashed password, default display name. *Layers: API, persistence, end-to-end.* | | | | Not started |
| AC-07 | M2 | Google sign-in: link, replace pending, reject unverified; ID token checks. *Layers: API, end-to-end with OIDC stub.* | | | | Not started |
| AC-08 | M3 | Title-only draft is private and owned; public request is not found. *Layers: API, end-to-end.* | | | | Not started |
| AC-09 | M3 | Preview saves first, matches details, only place to publish. *Layers: Component, end-to-end.* | | | | Not started |
| AC-10 | M3, M4 | Publication rejects invalid fields, links, markup and undescribed images. *Layers: API validation, end-to-end.* | | | | Not started |
| AC-11 | M3 | Publish assigns slug and timestamp; confirmation; in catalogue within 30 s. *Layers: API, end-to-end.* | | | | Not started |
| AC-12 | M4, M5 | Other accounts cannot read previews or draft media, or write. *Layers: API authorisation (preview, media, writes), end-to-end.* | | | | Not started |
| AC-13 | M3 | Valid published edit appears; invalid edit changes nothing. *Layers: API, end-to-end.* | | | | Not started |
| AC-14 | M5 | Withdraw and republish; audit; slug and first publication kept. *Layers: API, audit, end-to-end.* | | | | Not started |
| AC-15 | M1, M5 | Ended events leave discovery and are frozen. *Layers: API with controlled clock, end-to-end.* | `EventVisibilityApiTests` (controlled clock), `discovery.spec.ts` `[AC-15]` |  | Local run, 10 December 2026, uncommitted M1 changes on f2bb65d. No CI run yet. | Partial: public behaviour passes locally; owner behaviour is M5 |
| AC-16 | M5 | Only never-published drafts can be deleted. *Layers: API, end-to-end.* | | | | Not started |
| AC-17 | M6 | Report form with bot challenge; stored, emailed, rate-limited. *Layers: API, end-to-end.* | | | | Not started |
| AC-18 | M6 | Operator hide and unhide; owner notice; audit; console isolation. *Layers: Security, audit, end-to-end.* | | | | Not started |
| AC-19 | M6 | Suspension and reinstatement of events and sessions. *Layers: API, session revocation, end-to-end.* | | | | Not started |
| AC-20 | M2 | Display name and password management with notice. *Layers: API, end-to-end.* | | | | Not started |
| AC-21 | M7 | Account deletion with re-authentication and anonymisation. *Layers: API, persistence, end-to-end.* | | | | Not started |
| AC-22 | M1, M8 | No booking, payment, price, external link or subscription anywhere. *Layers: End-to-end sweep, manual review.* | `discovery.spec.ts` `[AC-22]` (discovery pages only) |  | Local run, 10 December 2026, uncommitted M1 changes on f2bb65d. No CI run yet. | Partial: full sweep is M8 |
| AC-23 | M8 | Keyboard and mobile use on supported browsers. *Layers: Automated accessibility checks, Firefox and WebKit runs, manual review.* | | | | Not started |
| AC-24 | M3, M4 | Repeated writes, bad uploads and publication limit. *Layers: API concurrency and validation, end-to-end.* | | | | Not started |
| AC-25 | M2 | Password recovery and sign-out. *Layers: API, end-to-end.* | | | | Not started |
| AC-26 | M3 | Contact email only when acknowledged; optional information. *Layers: API, component, end-to-end.* | | | | Not started |
| AC-27 | M5 | My Events statuses and filter. *Layers: API, component, end-to-end.* | | | | Not started |

## Deviations

| SRS requirement | Deviation | Reason |
| --- | --- | --- |
| FR-DET-11, NFR-SEO-01, NFR-SEO-03 | No server-rendered per-event metadata or sitemap at launch | Pure single-page application (TR-04) |
