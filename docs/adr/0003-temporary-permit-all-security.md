# ADR 0003: Permit all requests until M2

**Status** Proposed  
**Date** 9 December 2026  
**Related** [ADR 0001](0001-m0-foundation.md) · [Implementation plan, M0 and M2](../implementation-plan.md#m2-accounts-and-identity) · TR-07

## Context

M0 adds Spring Security, but accounts and sessions don't arrive until M2. Without configuration, Spring Security would protect every endpoint and generate a default user. The only API endpoints in M0 are reads of public data.

## Decision

Use one temporary security filter chain that permits every request and has CSRF protection turned off. Exclude Spring Boot's default user configuration.

M2 replaces the chain with the user filter chain and cookie-based CSRF protection. The frontend fetch client already sends the CSRF header when the cookie is present.

## Consequences

- Public endpoints can be built in M0 and M1 without authentication scaffolding.
- The API has no access control or CSRF protection until M2. No write endpoint may be added before then.
- Security headers are unaffected, because a separate servlet filter sets them (ADR 0001).
- Nothing enforces the removal. M2 must delete the chain and test that protected requests are refused.
