# ADR 0002: Use a community MinIO fork for local development and CI

**Status** Proposed  
**Date** 9 December 2026  
**Related** [ADR 0001](0001-m0-foundation.md) · [Technical requirements §1 and §10.1](../requirements/cool-booking-system-technical-requirements.md)

## Context

The technical requirements name MinIO as the S3-compatible stand-in for Cloudflare R2 in local development and browser tests, with pinned image versions. While implementing M0, the official MinIO images could not be pulled from Docker Hub or Quay.

## Decision

Use `pgsty/minio`, a community-maintained fork of MinIO, pinned to `RELEASE.2026-08-04T00-00-00Z`. Use it for local development and CI only. Deployed environments use Cloudflare R2.

The image includes the `mc` client, so the bucket-creation step uses the same image.

## Alternatives considered

| Alternative | Why not |
| --- | --- |
| Another S3-compatible server, such as SeaweedFS or Versity S3 Gateway | Departs further from the MinIO named in the technical requirements. Neither was tried. |

## Consequences

- The MinIO interface, console and `mc` commands stay available.
- Local development and CI depend on a third-party image. If it stops being maintained, another S3-compatible server is needed.
- Only bucket creation has been exercised. The application doesn't use object storage until M4, which should confirm that the behaviour it relies on also holds on R2.
