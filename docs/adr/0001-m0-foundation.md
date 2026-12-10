# ADR 0001: M0 foundation

**Status** Proposed  
**Date** 9 December 2026  
**Related** [Implementation plan, M0](../implementation-plan.md#m0-foundation) · [Technical requirements v0.3](../requirements/cool-booking-system-technical-requirements.md) · [SRS v1.2](../requirements/cool-booking-system-srs.md)

## Context

M0 sets up the repository, toolchain and delivery pipeline that later milestones build on. It has no user features. Its exit criteria are that a smoke end-to-end test loads the application shell and `GET /api/categories` returns the seeded categories.

The technical requirements already fix the main choices: a React and TypeScript single-page application, a Java 21 and Spring Boot MVC service, PostgreSQL with Flyway, and one origin serving both in production. This record does not reopen them. It captures the decisions made while implementing M0, including the places where the implementation departs from the plan. Two have their own records: the object storage image ([ADR 0002](0002-minio-community-fork.md)) and the temporary security setup ([ADR 0003](0003-temporary-permit-all-security.md)).

## Decision

### Local stack

1. **Pin PostgreSQL 18.7**, in both `compose.yaml` and the Testcontainers base class. 19.0 was available but has not been tested with this stack.
2. **Start the bucket-creation step separately in CI.** `docker compose up --wait` reports failure when a one-shot container exits, even successfully.
3. **Allow fallback credentials in the `local` profile.** They only open throwaway containers bound to the loopback interface. The `prod` profile has no fallbacks, so a missing variable stops start-up.

### Backend

4. **Serve the SPA through a resource resolver, not a controller.** The plan calls for a Spring controller. A catch-all controller takes precedence over static resource handlers and would intercept the built files. The resolver serves existing files as they are, returns `index.html` for other browser routes, and keeps 404 for unknown API paths and missing files. It treats a dot in the last path segment as a file request.
5. **Set security headers in a servlet filter that runs before Spring Security**, so rejected requests carry them too and they don't depend on any one filter chain. Inline styles are allowed on the Swagger UI pages only, which need them.
6. **Return every API error as `ProblemDetail`**, with an `errors` list of field and message pairs for validation failures. Unexpected exceptions return a generic message and are logged. Security exceptions pass through to Spring Security.
7. **Return all categories, each with an `active` flag.** Inactive categories stay filterable, while forms must offer only active ones (SRS §7.4).

### Frontend

8. **Use React Router's data router** (`createBrowserRouter`), which supports the navigation blocking that M3's unsaved-changes warning needs.
9. **Run end-to-end tests against the packaged jar**, not the Vite dev server, so they exercise the single-origin routing and the Content Security Policy that production uses.

## Alternatives considered

| Decision | Alternative | Why not |
| --- | --- | --- |
| SPA fallback | A controller listing each browser route | Duplicates the client route table, and unknown routes would not reach the not-found page. |
| Security headers | Spring Security's header configuration | Would need repeating in each filter chain added by M2 and M6. |

## Consequences

### Positive

- Tests run against real PostgreSQL, and the browser tests run against the same packaging as production.
- A new API endpoint gets consistent error responses and security headers without extra work.
- All M0 backend, frontend and end-to-end checks pass locally.

### Negative and risks

- Browser routes that don't exist return HTTP 200 with the client's not-found page.
- The versions in `compose.yaml` and the Testcontainers base class must be updated together.
- Dependencies for later milestones are on the classpath before anything uses them.

### Follow-up

- Run the CI workflow on GitHub. It has been linted but never run, and M0 is not done until it passes.
- Decide before release whether API documentation stays enabled in `prod`.
- Replace the placeholder support address, `support@example.com`.
