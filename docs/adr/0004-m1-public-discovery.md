# ADR 0004: M1 public discovery

**Status** Proposed  
**Date** 10 December 2026  
**Related** [Implementation plan, M1](../implementation-plan.md#m1-public-discovery) · [ADR 0001](0001-m0-foundation.md) · TR-13, TR-14

## Context

M1 lets a guest browse, search and view events, read-only, over seeded data. Accounts, event creation and cover images come later. This record captures the decisions made while implementing it.

## Decision

### Data

1. **Create the full `event` table now** (`V2__events.sql`), with a `user_account` table holding only what is needed to own events. M2 extends it. A check constraint stops a published event from missing any field that publication requires. `operator_hidden_by` has no foreign key until the operator table arrives in M6.

### API

2. **Search with `GET /api/events`.** The criteria are query parameters, so a search is a safe, repeatable read that mirrors the catalogue URL. `POST` was considered and not chosen.
3. **Define visibility once**, in `PublicVisibility`. *Visible* means published with neither hide. *Discoverable* means visible and not ended. Details use the first, and the catalogue, collections and related events use the second.
4. **Query with `JdbcClient` and named parameters.** Keywords use `ILIKE` with `%`, `_` and `\` escaped. The selected Singapore dates become a half-open interval that an event must overlap. Every ordering ends with the event ID.
5. **Take "now" from an injected `Clock`**, so tests control which events are ongoing or ended.
6. **Return explicit response records**, uncached. The contact email is selected only when its display was acknowledged. Unknown, draft and hidden slugs give the same 404.
7. **Reject invalid criteria with a 400 and field errors.** This covers bad dates, an end date before the start date, an unknown region or sort order, and a page below 1. An unknown category key is not an error and matches nothing.

### Frontend

8. **Load page data in React Router loaders**, and keep all catalogue state in the URL.
9. **Render the description HTML as stored.** Only seeded content exists. M3 must sanitise on the server before it adds any way to write this field.
10. **Show the organiser's contact email as text**, not a `mailto:` link.

### Demo data

11. **Seed about 20 events in the `local` profile only.** The seeder runs at every start-up. It matches events by title under a demo account, moves their dates so they stay relative to today, and deletes nothing.

## Alternatives considered

| Decision | Alternative | Why not |
| --- | --- | --- |
| Search method | `POST` with a JSON body | A read would lose its safe, linkable form, and would need CSRF handling from M2. |
| Demo data | A Flyway migration | It would run in every environment and its dates would go stale. |

## Consequences

### Positive

- Discovery works end to end, and later milestones reuse the visibility rules, `EventCard` and `EventDetails`.

### Negative and risks

- The description is injected into the page unsanitised by the client. The Content Security Policy blocks inline scripts, but it is not a substitute for the M3 sanitiser.
- `ILIKE` with a leading wildcard can't use an ordinary index. Measure in M8 (NFR-PERF-02, OQ-10).
- Search has no rate limit yet (NFR-SEC-06, TR-08).
- A change to a seeded event's text in the code does not reach a database that already has it.

### Follow-up

- M3 adds the description sanitiser.
- M4 adds cover images in place of the fallback artwork.
