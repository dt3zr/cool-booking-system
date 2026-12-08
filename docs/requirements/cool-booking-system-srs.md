# Software Requirements Specification (SRS)

## Event Discovery and Ticketing Platform — Phase 1

| Document property | Value |
|---|---|
| Document version | 1.2 Draft |
| Document status | Requirements revised after stakeholder review; remaining TBD items listed in Section 16 |
| Date | 8 December 2026 |
| Project | Cool Booking System |
| Release | Phase 1 — Event discovery and event publishing |
| Reference product | See Section 1.4 |
| Launch market | Singapore |
| Intended audience | Product stakeholders, UI/UX designers, software engineers, QA engineers and project managers |

### Revision history

| Version | Date | Description |
|---|---|---|
| 1.0 Draft | 8 December 2026 | Initial high-level software requirements specification for Phase 1. |
| 1.1 Draft | 8 December 2026 | Review findings resolved and stakeholder decisions recorded: reference product anonymised; Singapore-only, in-person events in SGT; email-and-password plus Google authentication with verification before access; publish only from preview; two-state lifecycle (Draft ⇄ Published) with audited withdrawal; ended-event freeze; no prices or links; region filter; slug-based public URLs; Report listing form; minimal operator console with separate operator accounts and account suspension; account self-service and deletion; NFR priorities; complete Must-requirement acceptance coverage. |
| 1.2 Draft | 8 December 2026 | Decisions from the technical requirements review: minimum cover dimensions 1200 × 675 (OQ-11 decided); owners may edit operator-hidden events while the hide remains (OQ-16 decided); terms acknowledgement on first Google sign-in occurs before account creation; Google-only accounts re-authenticate with Google for deletion; a deleted account's email address may register a new account. |

> **Document convention:** The principal page areas (landing page, event catalogue, event details and Create Event), the free-account requirement for event creation and the exclusion of ticket booking are confirmed project scope. Decisions recorded in version 1.1 (see Section 16) are confirmed. Other requirements are proposed baseline requirements necessary to make those features usable and safe. Items explicitly marked **TBD** require stakeholder decisions. The document describes what the system shall do, not a mandated implementation technology or a pixel-perfect reproduction of the reference product.

## Table of contents

1. [Introduction](#1-introduction)
2. [Overall description](#2-overall-description)
3. [Scope and release boundaries](#3-scope-and-release-boundaries)
4. [User roles and permissions](#4-user-roles-and-permissions)
5. [Information architecture and navigation](#5-information-architecture-and-navigation)
6. [Functional requirements](#6-functional-requirements)
7. [Business rules](#7-business-rules)
8. [Data requirements](#8-data-requirements)
9. [External interface requirements](#9-external-interface-requirements)
10. [Non-functional requirements](#10-non-functional-requirements)
11. [User journeys and use cases](#11-user-journeys-and-use-cases)
12. [Error handling and exceptional conditions](#12-error-handling-and-exceptional-conditions)
13. [Acceptance criteria and traceability](#13-acceptance-criteria-and-traceability)
14. [Assumptions, dependencies, constraints and accepted risks](#14-assumptions-dependencies-constraints-and-accepted-risks)
15. [Phase 2 and later-phase considerations](#15-phase-2-and-later-phase-considerations)
16. [Open questions and decisions](#16-open-questions-and-decisions)
17. [Glossary](#17-glossary)

---

## 1. Introduction

### 1.1 Purpose

This Software Requirements Specification (SRS) defines the high-level functional, data, interface and non-functional requirements for Phase 1 of a web-based event discovery and ticketing platform inspired by the reference product (Section 1.4).

The long-term product will enable users to discover events and book tickets online. Phase 1 establishes the public event discovery experience and enables registered users to create and publish their own in-person events in Singapore. It deliberately excludes ticket booking and all associated transaction processing.

This document provides a shared baseline for product planning, interface design, technical design, implementation, testing and acceptance. It is not a detailed technical design or implementation plan.

### 1.2 Product objectives

The platform shall:

- Provide a public landing page that highlights events and encourages exploration.
- Provide a central searchable event catalogue that helps visitors discover relevant events.
- Provide a dedicated details page containing sufficient information about each published event.
- Allow anyone to register for a free account and create custom event listings.
- Ensure users can access public events without signing in.
- Give platform operators a minimal, controlled means to act on reported or prohibited listings.
- Establish a foundation for future ticket booking without exposing incomplete booking functionality in Phase 1.

### 1.3 Intended audience

| Audience | Intended use |
|---|---|
| Product owner / stakeholders | Validate scope, business rules and priorities. |
| UI/UX designers | Design page layouts, navigation, user flows and interaction states. |
| Software engineers | Derive architecture, domain models, interfaces and implementation tasks. |
| QA engineers | Develop functional, security, accessibility and acceptance tests. |
| Project managers | Estimate, plan and track the release. |

### 1.4 References

- [SISTIC Singapore](https://www.sistic.com.sg/) — hereafter referred to as **the reference product**; reference for event discovery and catalogue patterns.
- [Reference product — events listing](https://www.sistic.com.sg/events) — reference for the public event catalogue concept.
- [Reference product — create event](https://www.sistic.com.sg/create-event) — reference for the event organiser entry point; Phase 1 adopts a simpler free-account model rather than the reference product's service plans.

This section is the only place the reference product is named. These references are conceptual inspiration. The reference product's branding, proprietary assets, event content and commercial processes are not requirements for this product.

### 1.5 Requirement conventions

- **Shall** indicates a mandatory requirement for the Phase 1 baseline.
- **Should** indicates a desirable requirement that may be deferred if necessary.
- **May** indicates an optional capability or implementation choice.
- **TBD** indicates a decision not yet established by stakeholders.
- **Must** priority identifies a release-critical baseline requirement; **Should** identifies a desirable requirement; **Could** identifies an optional enhancement. Requirement wording and priority are aligned: *shall* corresponds to Must, *should* to Should and *may* to Could. Every functional and non-functional requirement carries a priority. No optional enhancement is required for Phase 1 acceptance unless subsequently approved.

---

## 2. Overall description

### 2.1 Product perspective

The product is a standalone, responsive web application consisting of a public-facing event discovery experience, an authenticated event management experience and a restricted operator console. It combines a browsable catalogue of published event listings with a free self-service publishing capability.

The application shall use a shared event data model so that an event created by an account can be displayed consistently on the landing page, event catalogue and event details page once published and eligible for public discovery.

### 2.2 Product functions

| Function | High-level description | Access |
|---|---|---|
| Landing page | Introduces the platform and displays automatically selected events. | Public |
| Event catalogue | Provides searchable and filterable event listings. | Public |
| Event details | Displays complete public information about a selected event and allows it to be reported. | Public |
| Account authentication | Supports free registration (email and password, or Google), email verification, sign-in, sign-out and password recovery. | Public / authenticated |
| Account settings | Supports editing the display name, changing or setting a password and deleting the account. | Authenticated |
| Create event | Provides an authenticated interface for entering, previewing and publishing custom event information. | Authenticated |
| Manage own events | Provides the minimum supporting capability to revisit, edit, withdraw and delete owned listings. | Authenticated |
| Operator console | Provides minimal tooling for reviewing reports, hiding events and suspending accounts. | Platform operators only |

Account, event-management and operator interfaces are supporting functions of the event discovery and creation features, rather than additional commercial product areas.

### 2.3 User characteristics

Visitors may be casual browsers, tourists, local residents or individuals looking for a specific event. Event creators may be independent organisers, community groups, businesses or individuals with limited technical experience. Users should not require knowledge of ticketing systems or website development to use the platform.

A single free account can be used to create and manage events. A separate organiser subscription, paid tier or paid account is not required. Phase 1 lists in-person events taking place in Singapore only.

### 2.4 Operating environment

The application shall be accessible through contemporary desktop and mobile web browsers. It shall support common screen sizes and standard web interaction methods, including keyboard and touch input. Native mobile applications are not required.

The choice of programming language, framework, database, search engine, identity service and hosting provider is deferred to the technical design phase, subject to the interfaces in Section 9.

### 2.5 Design principles

The product shall prioritise clear navigation, event-focused visual hierarchy, consistent event cards, accessible search and filters, straightforward forms and transparent publishing status. Public event discovery shall not be gated behind registration. Event creation shall have an explicit authentication boundary. Operator capabilities shall be separated from public user capabilities.

---

## 3. Scope and release boundaries

### 3.1 In scope — Phase 1

| ID | Capability | Description |
|---|---|---|
| SCP-01 | Landing page | Public entry point with featured events, category discovery and catalogue navigation. |
| SCP-02 | Event catalogue | Public event browsing, keyword search, category/region/date filters, sorting and result navigation. |
| SCP-03 | Event details | Public pages for individual published events, including event information, imagery and a Report listing action. |
| SCP-04 | Free account access | Registration (email and password, or Google), email verification, authentication, sign-out, password recovery and basic account self-service. |
| SCP-05 | Custom event creation | Authenticated event form, validation, draft saving, preview and publication from preview. |
| SCP-06 | Own-event maintenance | Minimal authenticated management of events created by the current account. |
| SCP-07 | Shared application services | Navigation, responsive layout, access control, validation, data persistence and operational security. |
| SCP-08 | Minimal operator console | Separately authenticated operator pages for reviewing reports, hiding/unhiding events and suspending/reinstating accounts. |

SCP-01 through SCP-05 represent the requested core capabilities. SCP-06 through SCP-08 are supporting requirements that make the requested capabilities practical and safe to operate.

### 3.2 Out of scope — Phase 1

| Excluded capability | Scope boundary |
|---|---|
| Ticket booking and reservations | No ability to reserve or purchase tickets, including free tickets. |
| Ticket inventory and allocations | No ticket stock, quotas, availability calculations or capacity enforcement. |
| Ticket types and transactional pricing | No purchasable ticket categories, dynamic pricing, booking fees or discount calculations. |
| Price information | No ticket or admission prices, fees or price text in any event field or display. |
| Interactive seat selection | No seating plans, seat reservation, seat locking or seat allocation. |
| Shopping cart and checkout | No cart, order review or checkout workflow. |
| Payment and financial transactions | No payment gateway, payment collection, settlement, invoices or refunds. |
| Ticket issuance and validation | No electronic tickets, QR codes, barcodes, ticket downloads or check-in tools. |
| Customer booking dashboard | No booking history, purchased tickets, ticket transfers or cancellation requests. |
| Paid account or subscription | No membership tiers, paid organiser plans or subscription billing. |
| Advanced organiser services | No analytics dashboard, revenue reports, team collaboration or marketing campaigns. |
| Online and hybrid events | Phase 1 lists in-person events in Singapore only; no online or hybrid formats or meeting details. |
| External links | No organiser website, ticketing, meeting or social-media links; URLs and domain names are rejected in free-text fields. |
| Additional reference-product areas | No dedicated attractions, promotions, editorial content, loyalty or culture-credit programmes, vouchers or venue directory. |
| Advanced community features | No reviews, ratings, comments, social feeds or personalised recommendations. |
| Full administrative back-office | No comprehensive admin dashboard (user management, category management, analytics or audit-log browsing). The minimal operator console (SCP-08) is in scope; a full dashboard is a later-phase candidate (Section 15). |
| External ticketing integration | No third-party booking handoff, external payment link or embedded checkout. |
| Account email change | Users cannot change their account email address in Phase 1. |
| Past-events browsing | No catalogue view of ended events; ended events are reachable only through their existing public URL. |

### 3.3 Phase 1 definition of success

A visitor can discover an event on the landing page, search or browse for events in the catalogue and view an event's details without an account. A verified user can create, preview, publish and maintain their own event listing using a free account. The published event is discoverable through the public experience. Anyone can report a listing, and an operator can hide it. No visitor can enter a booking or payment flow.

---

## 4. User roles and permissions

### 4.1 User roles

| Role | Description |
|---|---|
| Guest / Visitor | A user who has not signed in. Can access all public discovery features and report listings. |
| Registered User | A user with a verified, active free account. Has all guest privileges and can create and manage their own events and account. |
| Event Owner | A contextual relationship between a registered user and an event they created. Grants management permission for that event only; not a separate paid account or registration role. |
| Platform Operator | A staff member with a separate operator account (not a public user account) who signs in to the operator console to review reports, hide or unhide events and suspend or reinstate accounts. |

### 4.2 Permission matrix

In this table, *Registered user* means a signed-in user acting on an event they do **not** own; *Event owner* means the same user acting on an event they own.

| Action | Guest | Registered user | Event owner | Platform operator |
|---|---|---|---|---|
| View landing page, browse/search, view published event details | Yes | Yes | Yes | Yes (as a public visitor) |
| Report a listing | Yes | Yes | Yes | Not applicable |
| Register or sign in to a public account | Yes | Not applicable when signed in | Not applicable when signed in | No (uses operator sign-in) |
| Create a new event | No | Yes | Yes | No |
| View or preview an unpublished event | No | No | Own events only | Yes, read-only via console |
| Edit, publish or withdraw an event | No | No | Own events only, subject to BR-19 | No |
| Delete a never-published draft | No | No | Own events only | No |
| Hide or unhide an event | No | No | No | Yes |
| Review and resolve reports | No | No | No | Yes |
| Suspend or reinstate a user account | No | No | No | Yes |
| Book or purchase tickets | No | No | No | No |

All operator actions shall be audited (FR-OPS-03).

---

## 5. Information architecture and navigation

### 5.1 Sitemap

```text
Event Platform
├── Home / Landing Page
├── Events
│   ├── Search and Filter Results (within catalogue)
│   └── Event Details (one page per published event)
│       └── Report Listing
├── My Events [authentication required]
│   ├── Owned Event List
│   ├── Create Event (new event form)
│   ├── Edit Own Event
│   ├── Preview and Publish
│   └── Publication Confirmation
├── Account
│   ├── Sign In (email and password, or Google)
│   ├── Register (Free)
│   ├── Email Verification
│   ├── Password Recovery / Reset
│   ├── Account Settings [authentication required]
│   └── Sign Out
├── Operator Console [operator authentication required; not linked from public pages]
│   ├── Operator Sign In
│   ├── Reports
│   ├── Event Lookup (hide / unhide)
│   └── Account Lookup (suspend / reinstate)
└── Supporting Pages
    ├── Privacy Notice
    ├── Terms of Use / Event Content Rules
    └── Error / Not Found Pages
```

### 5.2 Route structure

Routes are illustrative and may change during technical design, provided the separation between public slugs and owner routes is preserved. Search and filters are intended to be represented in the catalogue URL where practical.

| Route | Purpose | Access |
|---|---|---|
| `/` | Landing page | Public |
| `/events` | Event catalogue, including search and filters | Public |
| `/events/{slug}` | Published event details | Public |
| `/events/{slug}/report` | Report listing form | Public |
| `/my-events` | Manage owned events | Authenticated |
| `/my-events/new` | Create event | Authenticated |
| `/my-events/{eventId}/edit` | Edit owned event | Owner |
| `/my-events/{eventId}/preview` | Preview and publish owned event | Owner |
| `/my-events/{eventId}/published` | Publication confirmation | Owner |
| `/sign-in` | Sign in (email and password, or Google) | Public |
| `/register` | Free account registration | Public |
| `/verify-email` | Email verification and resend | Public |
| `/forgot-password`, `/reset-password` | Password recovery and set-password | Public |
| `/account` | Account settings | Authenticated |
| `/privacy`, `/terms` | Legal information and content rules | Public |
| `/ops/sign-in` | Operator sign-in | Public (operator credentials only) |
| `/ops/reports`, `/ops/events`, `/ops/accounts` | Operator console | Operator |

Public event URLs use a slug fixed at first publication (BR-17). Event creation lives under `/my-events/new`, so no creation route can collide with a public slug. Owner routes use the internal event ID because drafts have no public slug.

### 5.3 Global navigation and page shell

The shared application shell shall provide:

- A brand logo or name linking to the landing page.
- An **Events** navigation item linking to the catalogue.
- A **Create Event** action linking to the authenticated creation flow.
- Search access directing users to catalogue results.
- A **Sign In** / **Register** entry point for guests, replaced by an account menu with **My Events**, **Account Settings** and **Sign Out** for authenticated users.
- A footer containing relevant navigation, privacy and terms/content-rules links, and a support contact.

The layout shall adapt to smaller screens, maintaining access to all primary navigation functions. The operator console uses a separate minimal shell and is not linked from public navigation.

---

## 6. Functional requirements

### 6.1 Shared layout and navigation (FR-NAV)

| ID | Requirement | Priority |
|---|---|---|
| FR-NAV-01 | The system shall provide consistent global navigation across principal public and authenticated pages. | Must |
| FR-NAV-02 | Selecting the brand logo shall navigate to the landing page. | Must |
| FR-NAV-03 | The Events navigation item shall open the event catalogue. | Must |
| FR-NAV-04 | The Create Event action shall open the creation page for authenticated users, or for guests a sign-in page that also offers free registration and Google sign-in. | Must |
| FR-NAV-05 | The navigation shall reflect the current authentication state and expose appropriate account actions. | Must |
| FR-NAV-06 | The system shall provide a responsive footer with links to key public destinations, legal notices, content rules and a support contact. | Must |
| FR-NAV-07 | The system shall provide clear loading, empty, success and error states where applicable. | Must |
| FR-NAV-08 | The system should provide breadcrumb navigation on event details and nested management pages where useful. | Should |

### 6.2 Landing page (FR-HOME)

#### 6.2.1 Purpose

The landing page is the primary entry point for discovering events. It should emphasise event imagery and meaningful discovery pathways, drawing on the reference product's event-oriented homepage without reproducing all its marketing sections.

#### 6.2.2 Page sections

| Section | Description | Priority |
|---|---|---|
| Global header | Shared navigation, search and account access. | Must |
| Hero / featured events | Prominent published upcoming or ongoing events selected by BR-20, with event details actions. A carousel is optional. | Must |
| Quick search | A keyword input and search action leading to the event catalogue. | Must |
| Upcoming and ongoing events | A collection of upcoming or ongoing public events, with date and title information. | Must |
| Browse by category | Category links or cards providing a shortcut to filtered catalogue results. | Must |
| Browse all events | A link to the unfiltered event catalogue. | Must |
| Recently published events | A collection of recently published upcoming or ongoing events. | Should |
| Create Event call to action | Invites visitors to create an event using a free account. | Must |
| Global footer | Shared secondary navigation and legal links. | Must |

#### 6.2.3 Requirements

| ID | Requirement | Priority |
|---|---|---|
| FR-HOME-01 | The system shall display the landing page without requiring authentication. | Must |
| FR-HOME-02 | The system shall display an event-focused hero showing featured events selected according to BR-20, with a discoverable navigation action. | Must |
| FR-HOME-03 | The system shall display upcoming or ongoing published events using reusable event cards. | Must |
| FR-HOME-04 | Selecting an event card shall navigate to that event's public details page. | Must |
| FR-HOME-05 | The system shall allow keyword searches from the landing page and transfer the search terms to the catalogue. | Must |
| FR-HOME-06 | Selecting a category shall open the catalogue with that category applied. | Must |
| FR-HOME-07 | The system shall provide a clear link to browse all events. | Must |
| FR-HOME-08 | The system shall provide a Create Event call to action with a free-account authentication pathway. | Must |
| FR-HOME-09 | Landing page collections shall exclude draft, hidden and ended events. | Must |
| FR-HOME-10 | The system shall display appropriate fallback content if no eligible events are available. | Must |
| FR-HOME-11 | The system should display a recently published events collection, ordered by first publication timestamp (BR-18). | Should |

Featured selection follows BR-20. Phase 1 has no paid placement, popularity ranking or manual curation.

### 6.3 Event catalogue (FR-CAT)

#### 6.3.1 Purpose

The Events page is the primary searchable catalogue of the application. Visitors shall be able to discover events systematically through keyword search, filters and sorting.

#### 6.3.2 Page sections

| Section | Description |
|---|---|
| Global header | Shared navigation. |
| Page heading | Identifies the page as the public event catalogue. |
| Search input | Supports searching by relevant keywords. |
| Category filter | Narrows the catalogue to one or more event categories. |
| Region filter | Narrows the catalogue to one or more Singapore regions. |
| Date filter | Limits results to events overlapping a chosen date range (SGT). |
| Active filters and reset | Shows applied filters and allows their individual removal or a clear-all. |
| Results counter | Indicates the number of matching events. |
| Sort control | Allows selection of supported result orderings. |
| Results grid or list | Presents matching events as reusable event cards. |
| Pagination or load more | Provides access to additional results without unbounded initial loading. |
| Empty / error state | Explains no results or failed retrieval and offers recovery actions. |
| Global footer | Shared secondary navigation. |

#### 6.3.3 Search, filtering and sorting requirements

| ID | Requirement | Priority |
|---|---|---|
| FR-CAT-01 | The system shall provide a publicly accessible catalogue of eligible published events. | Must |
| FR-CAT-02 | The system shall support keyword search over event titles, short summaries, descriptions, category labels, venue names, venue addresses and public organiser names. | Must |
| FR-CAT-03 | Keyword matching shall be case-insensitive and shall ignore leading and trailing whitespace. A blank query shall behave as no keyword constraint. | Must |
| FR-CAT-04 | The system shall allow filtering by one or more event categories. | Must |
| FR-CAT-05 | The system shall allow filtering by a valid inclusive calendar date range interpreted in Asia/Singapore time (BR-15). Events shall match if their time interval overlaps the selected range. | Must |
| FR-CAT-06 | The system shall combine a keyword query with all active filter groups (all groups must match); multiple values selected within one filter group shall match any selected value. | Must |
| FR-CAT-07 | The system shall display the total number of events matching the active query and filters. | Must |
| FR-CAT-08 | The system shall allow users to remove individual filters and to clear all criteria; the clear-all action shall clear all filters and the keyword query. | Must |
| FR-CAT-09 | The system shall support sorting by event date (default) and by most recently published. Event-date ordering shall be ascending by start instant, so ongoing events appear before upcoming events. Recently-published ordering shall be descending by first publication timestamp (BR-18). Ties shall be broken by event ID. | Must |
| FR-CAT-10 | The system shall display results using a bounded result set with pagination or an equivalent load-more mechanism. | Must |
| FR-CAT-11 | Selecting a result shall open the corresponding public event details page. | Must |
| FR-CAT-12 | The system shall provide a meaningful empty state that keeps the current criteria visible and offers to revise them or clear all. | Must |
| FR-CAT-13 | The system shall exclude draft, hidden and ended events from catalogue results. Phase 1 provides no past-events view. | Must |
| FR-CAT-14 | The system should preserve search terms, filter values, sort order and result position when the user returns from an event details page. | Should |
| FR-CAT-15 | The system should encode query, filters and sort state in shareable catalogue URLs. | Should |
| FR-CAT-16 | The system shall allow filtering by one or more Singapore regions (Central, North, North-East, East, West). | Must |

There is no ticket price or availability filter in Phase 1 because the platform does not maintain ticket products, inventory or prices. There is no event-format filter because all Phase 1 events are in person.

#### 6.3.4 Reusable event card

| Field / component | Behaviour |
|---|---|
| Cover image | Displays event artwork, with the organiser's image description as alternative text (or empty alternative text if marked decorative), or a platform fallback image. |
| Title | Displays the event's public title, with safe truncation where needed. |
| Category | Displays a human-readable event category. |
| Event date / time | Displays the date or date range in Singapore time. |
| Venue and region | Displays the venue name and region. |
| Status indicator | Displays "Happening now" for ongoing events where applicable. |
| Short summary | Optional compact description. |
| Details link | Navigates to the public event details page; the card may also be clickable. |

| ID | Requirement | Priority |
|---|---|---|
| FR-CARD-01 | The system shall use a consistent event card component on landing page and catalogue collections. | Must |
| FR-CARD-02 | The card shall render event title, category, date, venue name and region using the same source event record as the details page. | Must |
| FR-CARD-03 | The card shall provide an accessible link to the event details page, appropriate image alternative text and a fallback when artwork is missing or unavailable. | Must |
| FR-CARD-04 | The card shall not display ticket inventory, prices, external links or booking actions. | Must |

### 6.4 Event details page (FR-DET)

#### 6.4.1 Purpose

The event details page provides the public information necessary for a visitor to understand what an event is, when and where it takes place, and who organises it. It shall not accept ticket bookings.

#### 6.4.2 Page sections

| Section | Description |
|---|---|
| Global header | Shared navigation. |
| Event cover image | Primary promotional artwork or a fallback. |
| Event identity | Title, category and temporal status where applicable (Happening now, Event Ended). |
| Essential event information | Date and start/end time in Singapore time (labelled SGT), venue name and region. |
| Event overview / description | Detailed explanation of the event, programme or experience (formatted text without links). |
| Venue information | Public venue name, address and region. |
| Organiser information | Public organiser name and optional public contact email. |
| Additional information | Optional admission guidelines (without prices) or accessibility information provided by the organiser. |
| Report listing | An action to report the listing to the platform. |
| Related events | Optional collection of eligible events in the same category. |
| Return to events | Navigation back to the catalogue. |
| Global footer | Shared secondary navigation. |

#### 6.4.3 Requirements

| ID | Requirement | Priority |
|---|---|---|
| FR-DET-01 | Each published event shall have a uniquely addressable public details page at its slug URL. | Must |
| FR-DET-02 | The system shall allow public details pages to be viewed without authentication. | Must |
| FR-DET-03 | The page shall display the event title, category, description, date and time in Singapore time, venue name, venue address, region and public organiser name. | Must |
| FR-DET-04 | The page shall display the event cover image with its alternative text, or an appropriate fallback. | Must |
| FR-DET-05 | The system shall display the optional organiser contact email only if the organiser acknowledged public display, and optional admission or accessibility information only if provided. | Must |
| FR-DET-06 | The system shall distinguish ended events from upcoming or ongoing events when an ended event is accessed through its existing public link. | Must |
| FR-DET-07 | The system shall not disclose drafts (including previously published events that were withdrawn), hidden events or private data through public details pages or unauthenticated interfaces. Such URLs shall return the same not-found response as an unknown slug. | Must |
| FR-DET-08 | The page shall provide navigation back to public event discovery. | Must |
| FR-DET-09 | The page shall not include functional Buy Tickets, Book Now, seat selection, checkout, payment or external ticketing controls. | Must |
| FR-DET-10 | The system should display related eligible events using category matching, without requiring behavioural tracking. | Should |
| FR-DET-11 | The system should provide appropriate page metadata for shared links and search engines. | Should |
| FR-DET-12 | The page shall provide a Report listing action leading to the report form (FR-OPS-04). | Must |

### 6.5 Free account registration and authentication (FR-AUTH)

#### 6.5.1 Purpose

Account functionality enables event creation and establishes ownership of event records. Registration is free and shall not require payment information, a subscription or approval for a paid organiser plan. Phase 1 supports email-and-password accounts and Google sign-in; both identify the same person by verified email address, so one person has one account.

#### 6.5.2 Page sections

| Interface | Sections |
|---|---|
| Registration | Email, password, terms/privacy acknowledgement, Create Account action, Continue with Google action, sign-in link and validation feedback. |
| Sign in | Email and password, Continue with Google action, forgot-password link, sign-in action and registration link. |
| Verification | Verification instructions, resend action and completion feedback. |
| Password recovery | Email submission, reset link, set-new-password form and outcome feedback. |
| Account menu | Display name, My Events, Account Settings and Sign Out. |
| Account settings | Display name editing, change or set password, linked sign-in methods (read-only) and Delete Account. |

#### 6.5.3 Requirements

| ID | Requirement | Priority |
|---|---|---|
| FR-AUTH-01 | The system shall allow visitors to register for a free account without requiring a payment method or paid subscription. | Must |
| FR-AUTH-02 | The account identifier shall be the user's email address, normalised (trimmed and compared case-insensitively) and unique across accounts. Supported sign-in methods shall be email and password, and Google. | Must |
| FR-AUTH-03 | The system shall validate registration input and handle duplicate or invalid email addresses securely. | Must |
| FR-AUTH-04 | The system shall require users to acknowledge the terms before account creation (including first Google sign-in, where the acknowledgement step follows Google authentication and the account is created only on acceptance) and make the privacy notice accessible. | Must |
| FR-AUTH-05 | The system shall require authentication before allowing event creation, preview, management of owned events or access to account settings. | Must |
| FR-AUTH-06 | A guest attempting to create an event shall be sent to sign-in (offering registration and Google sign-in) and returned to the intended safe internal destination after successful authentication. | Must |
| FR-AUTH-07 | The system shall support sign-in and sign-out and enforce session expiry or invalidation. | Must |
| FR-AUTH-08 | The system shall support password recovery using a time-limited, single-use emailed reset link. Accounts created through Google may use the same flow to set a password. | Must |
| FR-AUTH-09 | The system shall enforce event ownership on all protected operations, including direct requests to backend interfaces. | Must |
| FR-AUTH-10 | The system shall avoid exposing private account information or revealing whether an account exists through unauthenticated registration, sign-in or recovery responses. | Must |
| FR-AUTH-11 | The system shall require email verification before an account can sign in or access any authenticated feature. Email-and-password accounts shall remain *Pending verification* until a time-limited, resendable verification link is used. A Google sign-in shall be accepted only if Google reports the email address as verified. | Must |
| FR-AUTH-12 | The system shall store passwords only as salted hashes produced by an established adaptive password-hashing algorithm, never in plaintext. | Must |
| FR-AUTH-13 | When a Google sign-in presents a verified email address matching an existing Active account, the system shall link Google as an additional sign-in method of that account. If the matching account is Pending verification, the pending registration and its unverified password shall be discarded and the account established through Google. | Must |
| FR-AUTH-14 | The system shall notify the account's email address whenever a sign-in method is linked or the password is changed or set. | Must |
| FR-AUTH-15 | On registration the display name shall default to the local part of the email address; users shall be able to edit it. The display name is private to the account and is not the public organiser name. | Must |
| FR-AUTH-16 | The system shall allow users to change their password (requiring the current password) or to set one if the account has none. | Must |
| FR-AUTH-17 | The system shall allow users to delete their account after re-authentication and explicit confirmation, with the effects defined in BR-24. Accounts without a password re-authenticate through a fresh Google sign-in. | Must |
| FR-AUTH-18 | Suspended accounts shall be unable to sign in, and their existing sessions shall be invalidated when suspension is applied. | Must |

Account statuses are *Pending verification*, *Active*, *Suspended* and *Deleted* (Section 8.2). Changing the account email address is not supported in Phase 1.

### 6.6 Custom event creation (FR-CRT)

#### 6.6.1 Purpose

The Create Event page shall allow a registered user to construct a custom event listing, save it as a draft, preview it and publish it to the public catalogue from the preview. It is an event-publishing feature rather than a ticketing service configuration interface.

#### 6.6.2 Page sections

| Section | Description |
|---|---|
| Page introduction | Explains how to create a free listing for an in-person event in Singapore, and that ticket booking, prices and external links are not available. |
| Basic information | Event title, category and short summary. |
| Event description | Detailed information about the event in limited rich text. |
| Date and time | Event start and end in Singapore time. |
| Venue | Venue name, venue address and region. |
| Event artwork | Cover image upload with 16:9 crop, image description or decorative indicator, replacement, removal and image preview. |
| Organiser information | Public organiser name and optional public contact email with public-display acknowledgement. |
| Additional information | Optional admission and accessibility details. |
| Publishing acknowledgement | Confirms content rights, compliance with the content rules and responsibility for the public listing. |
| Form actions | Save Draft (or Save Changes for a published event), Preview and Cancel / Back. |
| Preview actions | Publish (unpublished events), Back to Edit. |
| Feedback | Validation errors, unsaved changes, progress and outcome messages. |

#### 6.6.3 Event input fields

The following is the minimum field specification. Length limits are recommended starting values and shall be consistently enforced on the server.

| Field | Required to publish? | Constraints / notes |
|---|---|---|
| Event title | Yes | 3–150 characters after trimming. Also required to save a draft. |
| Category | Yes | One active category from the controlled list (Section 7.4). |
| Short summary | No | Up to 300 characters; may be derived for display if omitted. |
| Description | Yes | 1–10,000 characters of visible text. Limited rich text: paragraphs, headings, bold, italic, bulleted and numbered lists. Sanitised on the server against this allow-list; no links, images, scripts or embedded content. |
| Start date and time | Yes | Valid date and time in Singapore time. May be in the past only for an ongoing event (BR-07). |
| End date and time | Yes | Strictly after the start; must be in the future at publication or republication (BR-07). |
| Venue name | Yes | Up to 150 characters. |
| Venue address | Yes | Singapore address, up to 300 characters. |
| Region | Yes | One of Central, North, North-East, East, West. |
| Cover image | No | JPEG, PNG or WebP, at most 5 MB, cropped by the user to a 16:9 ratio during upload. The cropped region shall be at least 1200 × 675 pixels. Platform default artwork is used if omitted. |
| Image description | Conditional | Required when a cover image is supplied, unless the image is explicitly marked decorative. Up to 250 characters. |
| Public organiser name | Yes | Display name of the individual or organisation responsible for the event. |
| Public organiser contact email | No | Valid email address if supplied; explicit public-display acknowledgement required. |
| Admission information | No | Descriptive text only (for example age limits, dress code, entry requirements). No prices, fees or purchase information. |
| Accessibility information | No | Descriptive accessibility guidance. |
| Publishing acknowledgement | Yes | Explicit acknowledgement before publication. |

Phase 1 supports one continuous date/time interval per event, entered and displayed in Asia/Singapore time. The time zone is set by the system, not entered by the user. Multiple performance sessions, recurrence and purchasable ticket types are deferred. All free-text fields shall reject URLs and domain names (BR-22). Price information is prohibited by the content rules (BR-14).

#### 6.6.4 Requirements

| ID | Requirement | Priority |
|---|---|---|
| FR-CRT-01 | The system shall provide an event creation page accessible to authenticated, verified free accounts. | Must |
| FR-CRT-02 | The system shall allow users to enter the fields specified in Section 6.6.3. | Must |
| FR-CRT-03 | The system shall validate all publication-required fields and conditional field requirements. | Must |
| FR-CRT-04 | The system shall allow users to save an incomplete event as a private draft, provided a non-empty title is supplied and entered values satisfy applicable safety and storage constraints. | Must |
| FR-CRT-05 | The system shall associate a new event with the authenticated creator as its owner using server-enforced identity. | Must |
| FR-CRT-06 | The system shall allow the owner to preview the event using substantially the same presentation as the public details page, with an explicit draft/preview indicator. Opening Preview with unsaved changes shall first save them to the draft. | Must |
| FR-CRT-07 | The Publish action shall be available only on the preview page and shall apply all publication validations before making the event publicly accessible. | Must |
| FR-CRT-08 | The system shall display field-level validation feedback and preserve entered non-sensitive values following recoverable validation errors. | Must |
| FR-CRT-09 | The system shall accept supported cover image files, require a 16:9 crop, validate them and provide replacement or removal functionality. | Must |
| FR-CRT-10 | The system shall display a publication confirmation with a link to the published event details page. | Must |
| FR-CRT-11 | A successfully published eligible event shall become discoverable through the catalogue and eligible for landing page selection within the propagation target of NFR-PERF-03. | Must |
| FR-CRT-12 | The system shall prevent duplicate event creation or duplicate publication caused by repeated submission of the same operation. | Must |
| FR-CRT-13 | The system should warn users before discarding unsaved form changes. | Should |
| FR-CRT-14 | The system shall not require or provide ticket inventory, price tiers, seat plans, payment configuration, external links, online-meeting details or a paid organiser account. | Must |
| FR-CRT-15 | The system shall keep uploaded draft artwork private or otherwise inaccessible to unauthorised users until publication. | Must |
| FR-CRT-16 | The system shall reject URLs, web addresses and domain names in all free-text event fields, with field-level feedback (BR-22). | Must |
| FR-CRT-17 | The system shall restrict description formatting to the allow-list in Section 6.6.3 and sanitise it on the server; links, images, scripts and embedded content shall be removed or rejected. | Must |
| FR-CRT-18 | The system shall require an image description or an explicit decorative indicator whenever a cover image is supplied. | Must |
| FR-CRT-19 | The system shall apply a per-account publication rate limit (value TBD, OQ-18) and inform the user when it is reached. | Must |

### 6.7 Own-event management (FR-MGT)

#### 6.7.1 Purpose

This supporting feature enables creators to revisit their event records after leaving the creation page, correct event information, withdraw listings and delete unused drafts. It is a minimal event management interface, not a comprehensive organiser dashboard.

#### 6.7.2 Page sections

| Section | Description |
|---|---|
| My Events heading | Identifies the current user's event management area. |
| Create Event action | Starts another event listing. |
| Owned event list | Displays the current user's events with title, dates, lifecycle status (Draft, Published), temporal status (Upcoming, Ongoing, Ended), a "Previously published" indicator for withdrawn drafts and a "Hidden by platform" indicator with reason where applicable. |
| Status filter | Filtering by Draft, Published or Hidden by platform. |
| Event actions | Edit, Preview, Publish (from preview), View Public Page, Withdraw or Delete, as permitted by BR-19 and BR-21. |
| Empty state | Invites users to create their first event. |

#### 6.7.3 Requirements

| ID | Requirement | Priority |
|---|---|---|
| FR-MGT-01 | The system shall display event records owned by the authenticated user, including drafts. | Must |
| FR-MGT-02 | The system shall allow event owners to edit their own drafts and published events, except as restricted by BR-19. Saving a valid edit to a published event shall make it public immediately, without a separate publish step. | Must |
| FR-MGT-03 | The system shall apply publication validation to every save of a published event; if validation fails, the edit shall be rejected and the stored published event shall remain unchanged. | Must |
| FR-MGT-04 | The system shall display the lifecycle status, temporal status, hidden status and relevant date information for each owned event. | Must |
| FR-MGT-05 | The system shall allow the owner to withdraw a published event, including an ended event, after explicit confirmation. Withdrawal shall return the event to Draft and shall be recorded as a withdrawal activity (FR-OPS-03). | Must |
| FR-MGT-06 | Withdrawal shall stop public details access immediately and remove the event from all public discovery within the propagation target of NFR-PERF-03. | Must |
| FR-MGT-07 | The system shall allow a previously published draft to be republished from preview after validation, provided its end is in the future (BR-07) and it is not hidden. Republication shall keep the original slug and first publication timestamp. | Must |
| FR-MGT-08 | The system shall deny unauthorised access to other users' management screens, event operations and unpublished data. | Must |
| FR-MGT-09 | The system should provide filtering by status. | Should |
| FR-MGT-10 | The system shall allow the owner to permanently delete a draft that has never been published, after explicit confirmation (BR-21). | Must |
| FR-MGT-11 | The system shall enforce the ended-event restrictions of BR-19 and explain them to the owner when an action is unavailable. | Must |
| FR-MGT-12 | When an owned event is hidden by an operator, My Events shall show "Hidden by platform" with the operator's stated reason, the system shall email the owner, and the owner shall be directed to the support contact for appeals. | Must |

### 6.8 Platform operations and content safety (FR-OPS)

| ID | Requirement | Priority |
|---|---|---|
| FR-OPS-01 | Operators shall be able to hide any event (draft or published) with a mandatory reason, and to unhide it. | Must |
| FR-OPS-02 | The system shall prevent event owners from overriding an operator hide (BR-16). | Must |
| FR-OPS-03 | The platform shall record event creation, publication, edits to published events, withdrawal, deletion, hide and unhide, report resolution, account suspension and reinstatement, and account deletion with timestamps and actor identifiers (user or operator). | Must |
| FR-OPS-04 | The platform shall publish its event content rules and provide a Report listing form, reachable from every public event details page, collecting a reason category, a description and an optional reporter email address. | Must |
| FR-OPS-05 | The Report listing form shall be protected by a CAPTCHA or equivalent bot challenge and by per-IP rate limiting. | Must |
| FR-OPS-06 | Submitted reports shall be stored and operators shall be notified by email. | Must |
| FR-OPS-07 | The operator console shall be accessible only to operator accounts, which are separate from public user accounts. Operator accounts shall be created only by an existing operator or a controlled provisioning procedure; there is no self-registration. | Must |
| FR-OPS-08 | The operator console shall allow operators to list and filter reports (open or resolved), view a reported event including non-public data, hide or unhide the event and mark the report resolved with a note. | Must |
| FR-OPS-09 | Operators shall be able to suspend and reinstate a user account with a reason. Suspension shall invalidate the account's sessions and hide all of its published events; reinstatement shall restore visibility only of events hidden solely because of the suspension (BR-23). | Must |
| FR-OPS-10 | Operator sign-in shall use password authentication with secure hashing, sign-in rate limiting or lockout, and session expiry. Multi-factor authentication is deferred (accepted risk R-01). | Must |

A full administrative dashboard is a later-phase candidate (Section 15). Automated content moderation and a pre-publication review workflow are not part of Phase 1; events are published immediately after validation and moderated reactively through reports and operator hiding.

---

## 7. Business rules

### 7.1 Account and ownership rules

| ID | Rule |
|---|---|
| BR-01 | Anyone may browse and view publicly accessible event listings without an account. |
| BR-02 | Only authenticated users with verified, active accounts may create events; free accounts shall have access to creation without a paid subscription. |
| BR-03 | Every event shall have exactly one owning account in Phase 1. The owner identity shall be assigned by the server rather than accepted from client-provided ownership fields. |
| BR-04 | Event creators may manage only their own events. Transfer of ownership and collaborative organiser accounts are deferred. |
| BR-05 | Private account identifiers and credentials shall not be published as organiser contact data automatically. |

### 7.2 Event lifecycle

The event publication lifecycle has two statuses and is independent of the event's scheduled time.

| Status | Meaning | Public details accessible? | Public discovery eligible? |
|---|---|---|---|
| Draft | Event has never been published, or was withdrawn by its owner. | No | No |
| Published | Event has passed publication validation. | Yes, unless hidden | Yes, if not ended and not hidden |

**Hidden** is a separate enforcement state, not an owner-controlled status. It has two independent causes, stored separately: an *operator hide* (with reason) and a *suspension hide* (the owner's account is suspended). Either cause suppresses all public access. The owner-facing label for an operator hide is "Hidden by platform".

Scheduled time derives a separate temporal status using instants: **Upcoming** (now before start), **Ongoing** (start ≤ now < end) or **Ended** (now ≥ end).

```mermaid
stateDiagram-v2
    [*] --> Draft: Save new event
    Draft --> Draft: Save edits
    Draft --> Published: Preview, validate and publish
    Published --> Published: Save valid edits before end
    Published --> Draft: Withdraw (audited)
    Draft --> [*]: Delete never-published draft
```

Transitions are further constrained by BR-07 (publication requires a future end), BR-16 (hidden events cannot be made public by the owner), BR-19 (ended events) and BR-21 (deletion).

### 7.3 Publication and discovery rules

| ID | Rule |
|---|---|
| BR-06 | A draft may be incomplete, but publishing requires all mandatory fields, valid dates, venue name, venue address, region, an image description or decorative indicator for any cover image, and the publishing acknowledgement. |
| BR-07 | Publication and republication require the event end instant to be in the future. The start may be in the past, so an ongoing event can be published or republished. |
| BR-08 | An event end instant shall be strictly later than its start instant. Dates are stored as unambiguous instants; all entry and display use Asia/Singapore time and are labelled SGT. |
| BR-09 | Only published, non-hidden, upcoming or ongoing events shall appear in the catalogue and landing page collections. |
| BR-10 | Ended published events remain accessible via their existing public URL with an Ended label; they shall not appear in the catalogue or landing page collections. |
| BR-11 | Withdrawal or hiding shall stop public details access at the origin immediately and shall remove the event from search, catalogue, landing page and all caches within 30 seconds (NFR-PERF-03). |
| BR-12 | Event IDs shall remain stable when titles or event information are edited. Event title duplication is permitted because different organisers may use similar titles. |
| BR-13 | Event creators shall be responsible for event information accuracy and rights to submitted content. Publication shall require acceptance of the platform's content rules. |
| BR-14 | A published event is an informational listing only. Event content shall not include ticket or admission prices, fees or purchase information, and shall not imply that tickets are available or purchasable through the platform. This is enforced through the content rules, reports and operator hiding. |
| BR-15 | Catalogue date filters shall be interpreted in Asia/Singapore time using inclusive calendar dates converted to a half-open interval. Event intervals match when they overlap that interval. |
| BR-16 | A hidden event shall remain publicly inaccessible regardless of owner edits, withdrawal or attempts to publish or republish it. Only an operator can lift an operator hide; a suspension hide is lifted only by reinstatement. Owners may edit an operator-hidden event, subject to BR-19, so they can correct it; the hide remains until an operator lifts it. |
| BR-17 | An event's slug shall be generated from its title at first publication, made unique by appending a numeric suffix (-2, -3, …) where necessary, and never changed afterwards, including on title edits, withdrawal and republication. Drafts that were never published have no public slug. |
| BR-18 | The first publication timestamp is set once, at first publication. Recently-published ordering uses this timestamp; republication and edits shall not change it. |
| BR-19 | Once an event has ended, it shall not be edited. The owner may still withdraw it. An ended event that has been withdrawn remains a read-only draft that cannot be edited, republished or deleted; to run the event again, the owner creates a new event. |
| BR-20 | Featured (hero) selection: eligible events are published, non-hidden, upcoming or ongoing events. Ongoing events are listed first, ordered by soonest end; upcoming events follow, ordered by soonest start. Ties are broken by event ID. |
| BR-21 | Only drafts that have never been published may be permanently deleted. Previously published events can only be withdrawn, so that audit records and slugs remain consistent. |
| BR-22 | Free-text event fields shall not contain URLs, web addresses or domain names; such input is rejected on the server. The exact detection rules are TBD (OQ-19). |
| BR-23 | Suspending an account invalidates its sessions, prevents sign-in and applies a suspension hide to all of its events. Reinstatement removes the suspension hide only; events that also carry an operator hide remain hidden. |
| BR-24 | Deleting an account shall immediately invalidate its sessions, hide all of its events, delete its never-published drafts and their media, and erase or anonymise its personal data. Remaining event records and audit activity shall be retained in anonymised form for the retention period defined under DR-09, then purged. Because the email address is anonymised, it may be used to register a new account, which has no link to the deleted account's events. |
| BR-25 | Phase 1 events are in-person events taking place in Singapore. Every published event has a venue name, venue address and one region. |

### 7.4 Initial event categories

The initial taxonomy is a controlled set rather than unrestricted user-generated categories. The approved categories are Concert, Theatre, Musical, Comedy, Sports, Dance, Orchestra / Classical Music, Family Entertainment, Art / Exhibition, Lifestyle / Leisure, Workshops / Education and Other. Each event shall use one active category in Phase 1; multiple tags may be added later.

Proposed: if a category is later deactivated, it shall no longer be offered for new or edited events, but existing events keep it and remain discoverable and filterable under it.

---

## 8. Data requirements

### 8.1 Conceptual data model

The data model is implementation-independent. Entity names and fields are conceptual and do not prescribe physical database tables.

```mermaid
erDiagram
    USER_ACCOUNT ||--o{ SIGN_IN_METHOD : authenticates_with
    USER_ACCOUNT ||--o{ EVENT : owns
    CATEGORY ||--o{ EVENT : classifies
    EVENT ||--o| EVENT_MEDIA : has_cover
    EVENT ||--o{ REPORT : receives
    OPERATOR_ACCOUNT ||--o{ REPORT : resolves
    USER_ACCOUNT ||--o{ AUDIT_ACTIVITY : performs
    OPERATOR_ACCOUNT ||--o{ AUDIT_ACTIVITY : performs
    EVENT |o--o{ AUDIT_ACTIVITY : concerns
```

Each audit activity has exactly one actor, either a user account or an operator account, and concerns an event, a user account or both. Drafts may not have a category yet; a category is mandatory when published. Event media may be absent and replaced by platform fallback artwork.

### 8.2 Entity definitions

| Entity | Key information | Purpose |
|---|---|---|
| User Account | User ID, email (normalised, unique), display name, password hash (optional), status (Pending verification, Active, Suspended, Deleted), verification timestamp, suspension reason, terms acceptance, created/updated timestamps. | Identity and event ownership. |
| Sign-in Method | Method ID, user ID, type (password or Google), provider subject identifier, linked timestamp. | Links one person's account to each way they can sign in. |
| Operator Account | Operator ID, email, password hash, status (Active, Disabled), created by, created/updated timestamps, last sign-in. | Separate identity for platform operators. |
| Category | Category ID, label, slug/key, display order, active status. | Controlled event classification. |
| Event | Event ID, owner ID, category ID, slug (assigned at first publication), title, summary, description (sanitised rich text), start/end instants, time zone (system-set to Asia/Singapore), venue name, venue address, region, public organiser name, public organiser contact email and display acknowledgement, optional admission/accessibility information, lifecycle status (Draft, Published), operator hide (flag, reason, operator, timestamp), suspension hide (flag), publishing acknowledgement metadata, first and last publication timestamps, created/updated timestamps. | Source record for event creation, discovery and details. |
| Event Media | Media ID, event ID, storage reference, content type, file size, dimensions, crop data, image description or decorative indicator, upload timestamp, visibility. | Event cover artwork and metadata. |
| Report | Report ID, event ID, reason category, description, optional reporter email, abuse-control metadata, status (Open, Resolved), resolution note, resolving operator, created/resolved timestamps. | Listing reports for operator review. |
| Audit Activity | Activity ID, actor type and ID, subject event and/or account, action type, reason, timestamp and outcome. | Auditable publication, ownership, account and operator actions. |

### 8.3 Data validation and integrity

| ID | Requirement |
|---|---|
| DR-01 | Each user account, operator account, event, category, media and report record shall have a stable unique identifier. |
| DR-02 | Event ownership and published event category references shall remain valid. |
| DR-03 | The system shall persist event start and end as unambiguous instants together with the event's time zone (Asia/Singapore in Phase 1). |
| DR-04 | Publication timestamps shall be system-generated. The first publication timestamp is set once and supports the recently-published ordering (BR-18); the last publication timestamp records the most recent publication or republication. |
| DR-05 | Data validation shall be enforced on the server, even when client-side validation is also present. |
| DR-06 | Event creation, valid updates, status changes, hide states and corresponding public visibility shall remain consistent across application services. |
| DR-07 | Uploaded assets shall be associated with their owning event and shall not allow cross-account access to private content. |
| DR-08 | Public responses and search indexes shall contain only explicitly public event fields; private identity information, drafts and hidden events shall be excluded. |
| DR-09 | Before production launch, the system shall define and follow a retention, deletion and backup policy for account data, operator accounts, events, media, reports and audit activity, including the anonymised retention period after account deletion (OQ-17). |
| DR-10 | The system shall not collect payment details or generate transactional ticket, reservation or order records in Phase 1. |
| DR-11 | Event slugs shall be unique across all events and immutable once assigned (BR-17). |
| DR-12 | Operator hide and suspension hide shall be stored as separate attributes so that each can be applied and lifted independently (BR-23). |
| DR-13 | Reporter email addresses and abuse-control metadata are personal data and shall be handled under the retention policy (DR-09). |

---

## 9. External interface requirements

### 9.1 User interface

The application shall provide a consistent responsive visual system for navigation, forms, event cards, imagery, search, filters, buttons and feedback. Interaction patterns shall be consistent across public and authenticated pages. The operator console may use a simpler, utilitarian presentation. Exact styling, layout, branding and wireframes are separate design deliverables.

### 9.2 Software interfaces

| Interface | High-level requirement |
|---|---|
| Identity / authentication | Securely register and authenticate users with email and password, establish identity for protected event operations and separately authenticate operators. |
| Google sign-in | Authenticate users through Google using OpenID Connect and obtain a verified email address. |
| Event service | Create, retrieve, edit and change visibility of event records under access control. |
| Search / catalogue | Retrieve public events by query, filters, ordering and bounded result sets. |
| Media storage | Upload, validate, crop, store and serve artwork according to its visibility. |
| Email delivery | Deliver verification, password recovery, sign-in-method-linked and password-change notices, hidden-event notices to owners and report notifications to operators. |
| Bot protection | Provide a CAPTCHA or equivalent challenge for the Report listing form. |
| Operational logging | Record application errors, security-relevant actions and publication state changes. |

These are logical capability boundaries, not requirements for separate microservices or a particular API style. A single application may implement them.

### 9.3 Communication interfaces

Public, authenticated and operator application traffic shall use HTTPS in production. Sensitive credentials, session secrets and private content shall not be included in public URLs or exposed in diagnostic responses. Authentication callbacks (including Google sign-in redirects) and redirect destinations shall be validated.

### 9.4 Hardware and external systems

No specialised hardware or physical ticketing devices are required. No payment gateway, ticket scanning system, seat reservation service or external ticketing service shall be integrated as part of Phase 1.

---

## 10. Non-functional requirements

Must-priority non-functional requirements are release gates. Should-priority targets shall be measured before release and either met or explicitly accepted as documented deviations. Measurable values are initial targets to be confirmed against expected traffic, infrastructure and budget (OQ-13).

### 10.1 Performance and scalability

| ID | Requirement | Priority |
|---|---|---|
| NFR-PERF-01 | The landing page, catalogue and event details should achieve a Largest Contentful Paint (LCP) of 2.5 seconds or less at the 75th percentile of production page visits, measured separately for desktop and mobile where sufficient data exists. | Should |
| NFR-PERF-02 | The catalogue search/filter operation should return results within 1 second at the 95th percentile, excluding client network transit, under the agreed baseline workload. | Should |
| NFR-PERF-03 | Publication and edits of public events shall propagate to all public views and search results within 30 seconds under normal operating conditions. Withdrawal and hiding shall stop public details access at the origin immediately and shall invalidate all public caches and search results within 30 seconds. | Must |
| NFR-PERF-04 | Result collections shall use bounded retrieval and artwork shall be appropriately sized and optimised. | Must |
| NFR-PERF-05 | Performance should be tested against an initial baseline of 10,000 event records and 100 concurrent browsing users; the final workload, test environment and traffic mix are TBD. | Should |

### 10.2 Security

| ID | Requirement | Priority |
|---|---|---|
| NFR-SEC-01 | Production traffic shall use encrypted HTTPS connections. | Must |
| NFR-SEC-02 | Authentication, session management, Google sign-in, email verification and password reset shall use secure, established mechanisms. | Must |
| NFR-SEC-03 | Protected event operations shall enforce server-side authentication and resource-level ownership checks. | Must |
| NFR-SEC-04 | The application shall validate untrusted inputs and protect against common web vulnerabilities, including injection, cross-site scripting (including through rich-text descriptions), cross-site request forgery where relevant, broken access control and insecure redirects. | Must |
| NFR-SEC-05 | Media uploads shall be restricted by allowed content types and size, validated based on actual content, safely processed and prevented from executing as code. Maximum size: 5 MB per image; JPEG, PNG and WebP supported. | Must |
| NFR-SEC-06 | The system shall apply abuse controls (rate limits and, for the report form, a bot challenge) to registration, sign-in, verification resend, password recovery, event publication, listing reports, operator sign-in and search. Specific limits are TBD (OQ-18). | Must |
| NFR-SEC-07 | Secrets, credentials and production access keys shall not be exposed to clients or ordinary logs. | Must |
| NFR-SEC-08 | Sensitive operational actions shall be restricted and auditable. | Must |
| NFR-SEC-09 | The operator console shall be reachable only with an operator session; public user sessions shall never grant operator access. | Must |
| NFR-SEC-10 | Google sign-in shall validate the OpenID Connect state and nonce parameters, the token signature, audience and issuer, and the provider's email-verified claim. | Must |

### 10.3 Privacy and compliance

| ID | Requirement | Priority |
|---|---|---|
| NFR-PRIV-01 | The system shall minimise collection of personal information to what is needed for account access, event creation, reporting and service operation. | Must |
| NFR-PRIV-02 | The system shall distinguish public organiser information from private account information. | Must |
| NFR-PRIV-03 | The application shall make a privacy notice, terms of use and event content rules available before launch. | Must |
| NFR-PRIV-04 | The operator shall define a process for personal data access and correction requests, retention and incident handling. | Must |
| NFR-PRIV-05 | The platform shall comply with Singapore's Personal Data Protection Act 2012 (PDPA), including consent, purpose limitation, access, correction, protection, retention limitation and data breach notification obligations. | Must |
| NFR-PRIV-06 | Self-service account deletion shall erase or anonymise personal data as defined in BR-24. | Must |

### 10.4 Usability and accessibility

| ID | Requirement | Priority |
|---|---|---|
| NFR-UX-01 | The application shall provide usable layouts at common mobile, tablet and desktop widths without horizontal scrolling for ordinary content. | Must |
| NFR-UX-02 | Principal user flows shall be operable using keyboard navigation, with visible focus, semantic controls and accessible names. | Must |
| NFR-UX-03 | The application should target WCAG 2.2 Level AA accessibility, with conformance assessed through automated and manual testing. | Should |
| NFR-UX-04 | Form validation shall identify the relevant field and describe errors in understandable language without relying on colour alone. | Must |
| NFR-UX-05 | The application shall provide understandable success, loading, empty and error states and shall not imply booking is available. | Must |
| NFR-UX-06 | Event creation shall be understandable to a non-technical event organiser, including explanations of why URLs and prices are not accepted. | Must |

### 10.5 Reliability and availability

| ID | Requirement | Priority |
|---|---|---|
| NFR-REL-01 | The production service should target 99.5% monthly availability, measured at the public service boundary; planned maintenance policy is TBD. | Should |
| NFR-REL-02 | The system shall use durable persistence for accounts, events, reports and lifecycle states and shall avoid partial or inconsistent updates. | Must |
| NFR-REL-03 | Production data shall have a documented backup and restoration process, with a recovery point objective of 24 hours and a recovery time objective of 8 hours. | Must |
| NFR-REL-04 | Failed publication or update operations shall not expose incomplete or invalid event records. | Must |
| NFR-REL-05 | The platform shall support monitoring and alerting for significant application failures, email delivery failures and backup failures. | Must |

### 10.6 Compatibility and localisation

| ID | Requirement | Priority |
|---|---|---|
| NFR-COMP-01 | The application shall support the current and previous major versions of Chrome, Edge, Firefox and Safari, including supported mobile browsers. | Must |
| NFR-COMP-02 | The application shall support touch and keyboard/pointer interactions. | Must |
| NFR-COMP-03 | English shall be the interface language for Phase 1; additional languages are deferred. | Must |
| NFR-COMP-04 | All event dates and times shall be entered and displayed in Asia/Singapore time and clearly labelled SGT. | Must |

### 10.7 Maintainability and extensibility

| ID | Requirement | Priority |
|---|---|---|
| NFR-MNT-01 | Event discovery, account identity, operator identity, event ownership, event publishing, reporting and media management shall have clearly defined responsibility boundaries. | Must |
| NFR-MNT-02 | The application shall reuse shared navigation, event card and event details presentation components where appropriate. | Must |
| NFR-MNT-03 | Automated tests shall cover critical business rules, protected operations, publication visibility and key end-to-end user journeys. | Must |
| NFR-MNT-04 | The system shall provide documented configuration, deployment and operational procedures appropriate to the selected architecture, including operator account provisioning. | Must |
| NFR-MNT-05 | The event identity, time zone and schedule model should be designed to support later association with ticketing entities, multiple time zones and online events without implementing those features prematurely. | Should |

### 10.8 Search engine discoverability

| ID | Requirement | Priority |
|---|---|---|
| NFR-SEO-01 | Public event pages should provide stable slug URLs, meaningful titles, descriptions and shareable metadata. | Should |
| NFR-SEO-02 | The system shall prevent previews, drafts, hidden events, account pages and the operator console from being exposed to public search indexing. Access control shall not depend on crawler directives alone. | Must |
| NFR-SEO-03 | The system should provide a sitemap or equivalent discovery mechanism containing only intended public URLs and update it when event visibility changes. | Should |

---

## 11. User journeys and use cases

### 11.1 Principal user journeys

```mermaid
flowchart TD
    A[Landing page] --> B[Browse or search events]
    B --> C[Event catalogue]
    C --> D[Apply filters or sort]
    D --> C
    C --> E[View event details]
    E --> C
    E --> R[Report listing]
    A --> F[Create Event]
    F --> G{Signed in?}
    G -- No --> H[Sign in, register or continue with Google]
    H --> V[Verify email if not yet verified]
    V --> I[Event creation form]
    G -- Yes --> I
    I --> J[Save draft]
    J --> I
    I --> K[Preview - saves draft first]
    K --> L{Ready to publish?}
    L -- No --> I
    L -- Yes --> M[Validate and publish]
    M --> P[Publication confirmation]
    P --> N[Public event details]
```

### 11.2 UC-01 — Discover an event

| Attribute | Description |
|---|---|
| Actor | Guest or registered user |
| Preconditions | Application is accessible. At least one eligible event exists for the populated-results path. |
| Trigger | User visits the landing page or selects Events. |
| Main success scenario | 1. User opens the landing page. 2. System displays featured and other eligible events. 3. User selects an event card or browses the catalogue. 4. System displays the chosen event's public details. |
| Alternative flows | No events exist: display an empty/fallback state. Selected event becomes unavailable: show a safe not-found response. |
| Postcondition | User has viewed public event information without creating a booking. |

### 11.3 UC-02 — Search and filter events

| Attribute | Description |
|---|---|
| Actor | Guest or registered user |
| Preconditions | Public catalogue is available. |
| Trigger | User submits a search or changes a filter. |
| Main success scenario | 1. User enters a keyword. 2. User selects categories, regions and/or a date range. 3. System validates and applies criteria. 4. System displays matching events, count and ordering. 5. User opens a result. |
| Alternative flows | No results: keep criteria visible and offer refine or clear-all. Invalid date range: show validation feedback. Retrieval failure: show retry option. |
| Postcondition | User sees a consistent, bounded set of eligible matching events. |

### 11.4 UC-03 — Register or sign in to create an event

| Attribute | Description |
|---|---|
| Actor | Guest |
| Preconditions | User is not authenticated. |
| Trigger | User selects Create Event. |
| Main success scenario | 1. System presents sign-in with options to register or continue with Google. 2a. User registers with email and password; system sends a verification email; user follows the link and the account becomes Active. 2b. Alternatively, user continues with Google; system accepts the verified Google email and creates or links the account. 3. System establishes a session. 4. System returns the user to the event creation page. |
| Alternative flows | Invalid credentials: safe error feedback. Unverified account attempts sign-in: explain and offer to resend the verification email. Google email matches an existing account: link the method and send a notification (FR-AUTH-13–14). Google email not verified: reject. Suspended account: deny sign-in and refer to support. Password recovery requested: initiate secure recovery. |
| Postcondition | User is authenticated with a verified, active account and may create events. |

### 11.5 UC-04 — Create and save an event draft

| Attribute | Description |
|---|---|
| Actor | Registered user |
| Preconditions | User is authenticated with a verified, active account. |
| Trigger | User opens Create Event. |
| Main success scenario | 1. System displays creation form. 2. User enters a title and other event information. 3. User selects Save Draft. 4. System validates applicable storage constraints and persists an owned draft. 5. System confirms save. |
| Alternative flows | Missing title, URL in a text field or other invalid data: show field errors. Upload failure, unsupported image or missing image description: allow retry or removal. Session expiry: require re-authentication and protect private data. |
| Postcondition | Draft exists, is owned by the creator and is not publicly discoverable. |

### 11.6 UC-05 — Preview and publish an event

| Attribute | Description |
|---|---|
| Actor | Event owner |
| Preconditions | User is authenticated and is editing an event they own that is not hidden and whose end is in the future (or not yet entered). |
| Trigger | User selects Preview. |
| Main success scenario | 1. System saves any unsaved changes to the draft and shows the private preview. 2. User reviews the preview and confirms the publishing acknowledgement. 3. User selects Publish. 4. System revalidates ownership, data, end-in-future, URL ban, hide states and the publication rate limit. 5. System persists Published status; on first publication it assigns the slug and first publication timestamp. 6. System shows the publication confirmation with the public URL. 7. Event becomes discoverable within 30 seconds. |
| Alternative flows | Missing fields or invalid dates: return to the form with actionable errors; event stays a draft. Publication rate limit reached: explain and keep the draft. Event hidden: deny publication. Duplicate submission: return a consistent outcome. |
| Postcondition | Eligible event is publicly discoverable and viewable; no ticket products or orders are created. |

### 11.7 UC-06 — Edit or withdraw an owned event

| Attribute | Description |
|---|---|
| Actor | Event owner |
| Preconditions | User is authenticated and owns at least one event. |
| Trigger | User opens My Events. |
| Main success scenario | 1. System displays the owned event list. 2. User chooses Edit or Withdraw on an event. 3. For editing, system validates and saves changes (a published event's changes are public immediately); for withdrawal, system requests confirmation, returns the event to Draft and records the withdrawal. 4. System updates public visibility and confirms the outcome. |
| Alternative flows | Invalid changes: reject them; the stored event remains unchanged. Event has ended: Edit is unavailable; only Withdraw is offered. User cancels withdrawal: no change. Unauthorised request: deny access. |
| Postcondition | Event information or visibility is updated consistently across public views. |

### 11.8 UC-07 — Report a listing

| Attribute | Description |
|---|---|
| Actor | Guest or registered user |
| Preconditions | A published, visible event details page is open. |
| Trigger | User selects Report listing. |
| Main success scenario | 1. System displays the report form. 2. User selects a reason, describes the problem and optionally gives an email address. 3. User completes the bot challenge and submits. 4. System stores the report and notifies operators. 5. System confirms receipt. |
| Alternative flows | Bot challenge failed or rate limit reached: reject with explanation. Validation errors: show field errors. |
| Postcondition | An open report exists for operator review. |

### 11.9 UC-08 — Operator handles a report

| Attribute | Description |
|---|---|
| Actor | Platform operator |
| Preconditions | Operator has an active operator account. |
| Trigger | Operator receives a report notification or opens the console. |
| Main success scenario | 1. Operator signs in to the console. 2. Operator opens an open report and views the event. 3. Operator hides the event with a reason. 4. System stops public access, notifies the owner and records the action. 5. Operator resolves the report with a note. |
| Alternative flows | Report unfounded: resolve without hiding. Repeated abuse by the owner: suspend the account (FR-OPS-09). Hide was mistaken: unhide the event. |
| Postcondition | The report is resolved and any action is audited. |

### 11.10 UC-09 — Delete own account

| Attribute | Description |
|---|---|
| Actor | Registered user |
| Preconditions | User is authenticated. |
| Trigger | User selects Delete Account in Account Settings. |
| Main success scenario | 1. System explains the consequences. 2. User re-authenticates and confirms. 3. System applies BR-24 and signs the user out. |
| Alternative flows | Re-authentication fails or user cancels: no change. |
| Postcondition | The account can no longer sign in; its events are not publicly accessible; personal data is erased or anonymised. |

---

## 12. Error handling and exceptional conditions

| Scenario | Expected system behaviour |
|---|---|
| No published upcoming or ongoing events | Display a helpful empty/fallback state with available navigation and Create Event action. |
| No search matches | Keep the current criteria visible and offer refinement or clear-all (which clears filters and query). |
| Invalid date range | Reject the range and identify the error. |
| Missing publication fields | Keep the event as a draft (or leave the published event unchanged) and display field errors. |
| URL or domain name in a text field | Reject the field value and explain that links are not permitted. |
| Unsupported or oversized image, or missing image description | Reject safely and explain permitted formats, size and the description requirement. |
| Media or search service failure | Display a recoverable error state or fallback; do not misrepresent results. |
| Authentication required | Redirect or prompt for authentication using a safe internal return path. |
| Unverified account sign-in | Explain that verification is required and offer to resend the verification email. |
| Suspended account sign-in | Deny sign-in and refer the user to support. |
| Expired session | Require re-authentication before any further protected write. |
| Unauthorised event operation | Deny access without exposing another user's private event information. |
| Unknown slug, draft, withdrawn or hidden event URL | Return the same safe not-found response; no private record data. |
| Ended published event | Display event information with a clear Ended status. |
| Edit attempted on an ended event | Block the edit and explain that only withdrawal is possible. |
| Publication rate limit reached | Keep the draft and explain when publishing can be retried. |
| Report bot challenge failed or rate limit reached | Reject the report and explain. |
| Repeated publish submission | Avoid duplicate records and provide a consistent outcome. |
| Unexpected application failure | Display a generic user-safe error message; record diagnostic details securely. |

---

## 13. Acceptance criteria and traceability

### 13.1 High-level acceptance scenarios

| ID | Given / When | Expected result | Requirement references |
|---|---|---|---|
| AC-01 | Guest opens Home. | Public page loads with shared navigation, a hero ordered per BR-20, upcoming/ongoing events, category links, a browse-all link, a Create Event call to action and the footer, or an appropriate fallback when no events are eligible. | FR-HOME-01–03, FR-HOME-06–10, FR-NAV-01–03, FR-NAV-05–07, FR-CARD-01, BR-20 |
| AC-02 | Guest selects a landing page event card. | Matching event details load without login, showing title, category, description, SGT date/time, venue, address, region and organiser, with the cover image and its alternative text or a fallback; card and details show identical data; a link back to discovery is present. | FR-HOME-04, FR-CARD-01–03, FR-DET-01–04, FR-DET-08 |
| AC-03 | Guest searches a known keyword with two categories, one region and an overlapping date range, from Home and from the catalogue. | Only eligible matching events appear (any selected category, selected region, overlapping SGT dates); count is accurate; default ordering is by start ascending with ongoing events first; recently-published sort orders by first publication. | FR-HOME-05, FR-CAT-01–07, FR-CAT-09–11, FR-CAT-13, FR-CAT-16, BR-15, BR-18 |
| AC-04 | Guest searches for a term with no matching events. | Empty state keeps criteria visible and offers refinement or clear-all; clear-all resets filters and query. | FR-CAT-08, FR-CAT-12 |
| AC-05 | Guest selects Create Event. | Sign-in is required and offers free registration and Google sign-in without payment; after authentication the user returns to the creation page. | FR-NAV-04, FR-AUTH-01, FR-AUTH-05–06 |
| AC-06 | Guest registers with email and password. | Account is Pending verification and cannot sign in until the verification link is used; the password is stored only as a hash; afterwards sign-in succeeds and reaches the creation form; the display name defaults to the email local part. | FR-AUTH-02–04, FR-AUTH-07, FR-AUTH-11–12, FR-AUTH-15, FR-CRT-01 |
| AC-07 | A user signs in with Google: (a) verified email matching an Active account, (b) matching a Pending account, (c) Google reports the email as unverified. | (a) Google is linked to the existing account and a notification email is sent; (b) the pending registration is discarded and the account is established through Google; (c) sign-in is rejected. | FR-AUTH-11, FR-AUTH-13–14, NFR-SEC-10 |
| AC-08 | Authenticated user saves a draft with only a title. | Draft persists under that user's ownership, appears in My Events and is excluded from public discovery; any public request for it returns not-found. | FR-CRT-02, FR-CRT-04–05, FR-DET-07, FR-CAT-13, FR-MGT-01 |
| AC-09 | Owner selects Preview on a form with unsaved changes. | Changes are saved to the draft; preview matches the details page layout with a preview indicator; Publish is offered only on the preview page. | FR-CRT-06–07 |
| AC-10 | Owner attempts to publish with missing required fields, an end in the past, a URL in a text field, a description containing a link or script, or an image without a description. | Publication is rejected with field-level errors; disallowed markup is stripped or rejected; draft data is preserved. | FR-CRT-03, FR-CRT-07–09, FR-CRT-16–18, BR-06–08, BR-22 |
| AC-11 | Owner publishes valid event data from preview. | Status becomes Published, the slug and first publication timestamp are assigned, a confirmation with the public link is shown and the event appears in the catalogue within 30 seconds. | FR-CRT-10–11, FR-DET-01, BR-17–18, NFR-PERF-03 |
| AC-12 | Another account directly requests a private preview, draft media or write operation for someone else's event. | Access is denied and no private content is disclosed or changed. | FR-AUTH-09, FR-MGT-08, FR-CRT-15, NFR-SEC-03 |
| AC-13 | Owner saves (a) a valid edit and (b) an invalid edit to a published event. | (a) Public data reflects the update within 30 seconds; event ID and slug are unchanged. (b) The edit is rejected and the public event is unchanged. | FR-MGT-02–03, BR-12, BR-17, NFR-PERF-03 |
| AC-14 | Owner confirms withdrawal of a published event, then republishes it. | Event returns to Draft; its public URL returns not-found immediately and it leaves discovery within 30 seconds; the withdrawal is audited; on republication the original slug and first publication timestamp are kept. | FR-MGT-04–07, FR-OPS-03, BR-11, BR-17–18 |
| AC-15 | A published event's end time passes. | Event leaves discovery; its link shows Ended; the owner cannot edit it but can withdraw it; once withdrawn it cannot be edited, republished or deleted. | FR-DET-06, FR-MGT-11, BR-09–10, BR-19 |
| AC-16 | Owner deletes (a) a never-published draft and (b) a previously published draft. | (a) Draft is deleted after confirmation; (b) no delete action is available and direct requests are refused. | FR-MGT-10, BR-21 |
| AC-17 | Guest reports a listing. | Report form with bot challenge is shown; the report is stored and operators are emailed; repeated submissions are rate-limited. | FR-DET-12, FR-OPS-04–06, NFR-SEC-06 |
| AC-18 | Operator signs in to the console and hides a reported event with a reason; the owner then tries to republish it; the operator later unhides it. | Event is inaccessible publicly (origin immediately, caches within 30 seconds); owner sees "Hidden by platform" with the reason and receives an email; republication is refused; unhide restores visibility; every action is audited; a public user session cannot reach the console. | FR-OPS-01–03, FR-OPS-07–08, FR-OPS-10, FR-MGT-12, BR-16, NFR-SEC-09 |
| AC-19 | Operator suspends an account that has one operator-hidden event and two published events, then reinstates it. | Sessions are invalidated and sign-in is denied; all events are hidden; on reinstatement the two published events become visible again and the operator-hidden event stays hidden. | FR-AUTH-18, FR-OPS-09, BR-23 |
| AC-20 | User opens Account Settings. | User can edit the display name and change their password (or a Google-only user can set one); a notification email is sent for password changes. | FR-AUTH-14–16 |
| AC-21 | User deletes their account. | Re-authentication and confirmation are required; sessions end; all events become publicly inaccessible; never-published drafts are deleted; personal data is erased or anonymised; sign-in is no longer possible. | FR-AUTH-17, BR-24, NFR-PRIV-06 |
| AC-22 | User navigates any Phase 1 page. | No functional ticket booking, ticket issuance, checkout, payment, price display, external link or paid subscription workflow exists. | FR-CARD-04, FR-DET-09, FR-CRT-14, DR-10 |
| AC-23 | User completes discovery and event creation on supported desktop/mobile browsers using keyboard where appropriate. | Essential controls are accessible, feedback is clear, and workflows complete without ordinary content overflow. | NFR-UX-01–06, NFR-COMP-01–02 |
| AC-24 | Repeated or failed write requests, invalid media uploads and excess publications are exercised. | No duplicate events or invalid public records; uploads are rejected safely; the publication rate limit is enforced; recoverable errors are communicated. | FR-CRT-09, FR-CRT-12, FR-CRT-19, NFR-REL-02–04, NFR-SEC-05 |
| AC-25 | User requests password recovery or signs out. | Recovery uses a single-use, time-limited link and does not reveal whether the account exists; session is invalidated on sign-out and protected actions require authentication again. | FR-AUTH-07–08, FR-AUTH-10, NFR-SEC-02 |
| AC-26 | Owner publishes an event with an organiser contact email, admission and accessibility information, with and without the contact display acknowledgement. | Contact email is shown only when acknowledged; admission and accessibility information are shown only when provided. | FR-CRT-02, FR-DET-05 |
| AC-27 | Owner opens My Events with draft, published, ended, withdrawn and hidden events. | Each event shows lifecycle, temporal and hidden status with dates; the status filter works. | FR-MGT-01, FR-MGT-04, FR-MGT-09 |

### 13.2 Scope-to-requirement traceability

| Scope | Requirement groups | Principal acceptance coverage |
|---|---|---|
| SCP-01 Landing page | FR-HOME, FR-NAV, FR-CARD | AC-01, AC-02, AC-23 |
| SCP-02 Event catalogue | FR-CAT, FR-CARD | AC-03, AC-04, AC-15, AC-23 |
| SCP-03 Event details | FR-DET | AC-02, AC-11, AC-14, AC-15, AC-17, AC-22, AC-26 |
| SCP-04 Free account | FR-AUTH | AC-05, AC-06, AC-07, AC-20, AC-21, AC-25 |
| SCP-05 Event creation | FR-CRT | AC-06, AC-08–11, AC-22, AC-24, AC-26 |
| SCP-06 Own-event maintenance | FR-MGT | AC-12–16, AC-27 |
| SCP-07 Shared services | FR-NAV, DR, NFR | AC-01, AC-12, AC-22–25 |
| SCP-08 Operator console | FR-OPS | AC-17, AC-18, AC-19 |

### 13.3 Requirement-to-acceptance matrix

Every Must-priority functional requirement is covered by at least one acceptance scenario. Should-priority requirements without a scenario (FR-NAV-08, FR-HOME-11, FR-CAT-14, FR-CAT-15, FR-DET-10, FR-DET-11, FR-CRT-13) are verified by functional tests and reported under Section 13.4.

| Group | Requirement → acceptance scenario(s) |
|---|---|
| FR-NAV | 01, 02, 03, 05, 06, 07 → AC-01; 04 → AC-05 |
| FR-HOME | 01, 02, 03 → AC-01; 04 → AC-02; 05 → AC-03; 06–10 → AC-01 |
| FR-CAT | 01–07 → AC-03; 08 → AC-04; 09–11 → AC-03; 12 → AC-04; 13 → AC-03, AC-08; 16 → AC-03 |
| FR-CARD | 01 → AC-01, AC-02; 02, 03 → AC-02; 04 → AC-22 |
| FR-DET | 01 → AC-02, AC-11; 02–04 → AC-02; 05 → AC-26; 06 → AC-15; 07 → AC-08; 08 → AC-02; 09 → AC-22; 12 → AC-17 |
| FR-AUTH | 01 → AC-05; 02–04 → AC-06; 05, 06 → AC-05; 07 → AC-06, AC-25; 08 → AC-25; 09 → AC-12; 10 → AC-25; 11 → AC-06, AC-07; 12 → AC-06; 13 → AC-07; 14 → AC-07, AC-20; 15 → AC-06, AC-20; 16 → AC-20; 17 → AC-21; 18 → AC-19 |
| FR-CRT | 01 → AC-06; 02 → AC-08, AC-26; 03 → AC-10; 04, 05 → AC-08; 06 → AC-09; 07 → AC-09, AC-10; 08 → AC-10; 09 → AC-10, AC-24; 10, 11 → AC-11; 12 → AC-24; 14 → AC-22; 15 → AC-12; 16–18 → AC-10; 19 → AC-24 |
| FR-MGT | 01 → AC-08, AC-27; 02, 03 → AC-13; 04 → AC-14, AC-27; 05–07 → AC-14; 08 → AC-12; 09 → AC-27; 10 → AC-16; 11 → AC-15; 12 → AC-18 |
| FR-OPS | 01–03 → AC-18; 03 also → AC-14; 04–06 → AC-17; 07, 08 → AC-18; 09 → AC-19; 10 → AC-18 |

### 13.4 Phase 1 release acceptance

Phase 1 shall be considered ready for stakeholder acceptance when:

- All Must-priority functional requirements, business rules, data requirements and Must-priority non-functional requirements pass their agreed verification tests.
- All acceptance scenarios in Section 13.1 pass.
- Should-priority non-functional targets (performance, availability, accessibility) have been measured and either met or explicitly accepted as documented deviations; measurement limitations for pre-launch testing are documented.
- Public discovery, free registration (email and Google), verification, event creation/publishing, reporting and operator hiding work end to end.
- No critical or high-severity unresolved security defects or unauthorised private-content exposures remain.
- Privacy notice, terms of use, content rules, operator procedures, PDPA processes and data handling procedures are in place for public launch.
- Phase 2 booking functionality remains absent from the release.
- Outstanding Should/Could requirements are documented as delivered, deferred or rejected.

---

## 14. Assumptions, dependencies, constraints and accepted risks

### 14.1 Assumptions

- The platform is initially a web application for event information and publishing, not a transactional ticketing service.
- The initial market is Singapore: in-person events only, English interface, all times in Asia/Singapore, PDPA as the governing privacy law.
- A single free account type is sufficient; there is no separate paid organiser account.
- Event creators publish their own events immediately after validation and verification; moderation is reactive (reports and operator hiding).
- Events are represented by a single continuous date/time interval, one category and one region in Phase 1.
- A minimal own-event management interface is included to avoid irreversible or unmaintainable public listings.
- Discovery focuses on upcoming and ongoing events; ended public pages are retained for direct access.

### 14.2 Dependencies

- Approved event taxonomy (Section 7.4) and public event field definitions (Section 6.6.3).
- A chosen hosting and deployment environment, persistence mechanism and media storage capability.
- An email-and-password authentication capability and a registered Google OpenID Connect client.
- Email delivery infrastructure.
- A CAPTCHA or equivalent bot-protection service.
- Approved privacy notice, terms of use, event content rules, operator procedures and PDPA assessment.
- A controlled procedure for provisioning the first operator accounts.
- Seed/demo event content and artwork with appropriate rights for development and acceptance testing.

### 14.3 Constraints

- Phase 1 shall not collect booking or payment data or introduce transactional ticketing capabilities.
- Event creation shall not require a paid account, subscription or payment method.
- Public discovery shall remain accessible to unauthenticated users.
- The reference product is a functional design reference only; its brand identity and proprietary content are not to be copied.
- Budget, schedule, infrastructure, programming stack and expected traffic have not been specified.

### 14.4 Accepted risks

| ID | Risk | Mitigation / follow-up |
|---|---|---|
| R-01 | Operator accounts use password-only authentication. A compromised operator password would allow hiding any event and suspending any account. | Strong password policy, sign-in rate limiting, audit logging of every operator action and a small number of operator accounts. Operator MFA is a later-phase candidate (Section 15). |
| R-02 | Automatic URL rejection may produce false positives (for example "Node.js workshop"). | Clear explanation in the form; detection rules to be tuned during design (OQ-19). |
| R-03 | The price ban is enforced only reactively through reports and operator hiding. | Clear content rules shown at publication; operator review of reports. |

---

## 15. Phase 2 and later-phase considerations

Phase 2 is intended to introduce ticket booking. The following are candidate future capabilities, not approved Phase 1 deliverables or commitments to a specific design.

| Future capability | Relationship to Phase 1 |
|---|---|
| Ticket types, pricing and inventory | Associate transactional ticket products with published events or performances. |
| Multiple performances / sessions | Extend the event scheduling model to support independently bookable occurrences. |
| Ticket reservation | Introduce temporary inventory holds, expiration and availability enforcement. |
| Seating | Add seat maps and seat allocation for applicable events. |
| Cart and checkout | Add selected tickets, order review and customer transaction workflow. |
| Payments | Integrate payment processing, transaction reconciliation and applicable refund mechanisms. |
| Ticket issuance | Generate ticket records, confirmations and validation credentials after successful booking. |
| Customer ticket management | Extend account functionality with booking history and ticket access. |
| Organiser ticket management | Extend event ownership with ticket configuration, sales and reporting tools. |
| Transactional notifications | Send booking confirmations, event changes and transaction-related notices. |
| Full administrative dashboard | Extend the minimal operator console with user, category and content management, analytics and audit-log browsing. |
| Operator multi-factor authentication | Address accepted risk R-01. |
| Online and hybrid events | Add event formats, meeting details and the associated access rules. |
| External links | Allow organiser websites or other approved links. |
| Informational admission pricing | Allow price information before or alongside Phase 2 booking. |
| Account email change | Allow users to change their email with re-verification. |
| Regional expansion | Support additional countries, time zones and languages. |

Phase 1 should preserve stable event identifiers and slugs, clear event ownership, consistent schedules and separation between publication state and future ticket availability. It should not implement speculative booking endpoints, payment providers, inventory records, disabled checkout controls or placeholder purchase interactions merely to anticipate Phase 2.

---

## 16. Open questions and decisions

| ID | Decision required | Decision / proposed baseline | Status |
|---|---|---|---|
| OQ-01 | Product name and branding | Establish an original visual identity; use the reference product only as a functional reference. | TBD |
| OQ-02 | Initial target market and jurisdiction | Singapore; English interface; Asia/Singapore time; PDPA compliance. | Decided |
| OQ-03 | Authentication method | Email and password plus Google sign-in; email verification before any access; automatic linking of verified Google sign-ins to the matching account. | Decided |
| OQ-04 | Publishing policy | Immediate self-service publication after validation; reactive moderation through reports, operator hiding and account suspension. | Decided |
| OQ-05 | Own-event management scope | Draft saving, editing, preview, publish from preview, withdrawal to Draft, republication and deletion of never-published drafts. | Decided |
| OQ-06 | Homepage selection policy | BR-20: ongoing events by soonest end, then upcoming events by soonest start; no paid placement, popularity tracking or manual curation. | Decided |
| OQ-07 | Initial category taxonomy | Categories listed in Section 7.4. | Decided |
| OQ-08 | Event fields and limits | Fields in Section 6.6.3; in-person only; one continuous interval in SGT; region required. Length limits are recommended starting values. | Decided |
| OQ-09 | Ended events and withdrawal policy | Ended events keep their public link with Ended status, cannot be edited and may be withdrawn; withdrawal returns an event to Draft and is audited. | Decided |
| OQ-10 | Search behaviour | Case-insensitive keyword matching; multi-select category and region filters; date filter in SGT; default sort by start ascending. Exact tokenisation and fuzzy matching remain open. | Partly decided |
| OQ-11 | Image requirements | Optional cover image; 16:9 user crop of at least 1200 × 675; JPEG/PNG/WebP up to 5 MB; image description or decorative indicator required. | Decided |
| OQ-12 | Operational policy | Report form, minimal operator console, hiding with reason and owner notification, account suspension and reinstatement decided. Report response times and operator staffing remain open. | Partly decided |
| OQ-13 | Non-functional targets | Validate proposed traffic, performance, recovery, accessibility and availability targets against launch resources. | TBD |
| OQ-14 | Technology and deployment | Select architecture, authentication components, hosting, database, email and bot-protection services during technical design. | TBD |
| OQ-15 | Event pricing information | No price information in Phase 1 (BR-14); informational pricing is a later-phase candidate. | Decided |
| OQ-16 | Editing hidden events | Owners may edit an operator-hidden event to correct it, but the hide remains until an operator lifts it (BR-16). | Decided |
| OQ-17 | Retention periods | Retention period for anonymised event and audit records after account deletion, and for reports and reporter emails. | TBD |
| OQ-18 | Rate-limit values | Limits for publication, report submission, registration, sign-in, verification resend, password recovery and operator sign-in. | TBD |
| OQ-19 | URL detection rules | Define what counts as a URL or domain name (BR-22) and how false positives are minimised. | TBD |

No specific framework, database, paid service, external payment system or detailed implementation pattern has been selected in this SRS.

---

## 17. Glossary

| Term | Definition |
|---|---|
| Event | A publicly describable entertainment, cultural, sporting, educational or leisure experience held in person in Singapore, associated with a scheduled time interval. |
| Event catalogue | The primary searchable collection of publicly discoverable events. |
| Event card | A compact reusable event summary linking to a public details page. |
| Event owner | The registered account that owns and controls a particular event record. |
| Draft | An unpublished event (never published, or withdrawn by its owner), accessible only to its owner and, read-only, to platform operators. |
| Published | The lifecycle status of an event that has passed publication validation; public visibility is also subject to hiding. |
| Withdrawal | The owner action that returns a Published event to Draft; recorded in the audit activity. |
| Hidden | An enforcement state that suppresses all public visibility of an event, caused by an operator hide or by suspension of the owner's account; independent of the lifecycle status. Shown to owners as "Hidden by platform" when caused by an operator. |
| Upcoming / Ongoing / Ended | Time-derived states based on the event start and end instants, independent of publication status. |
| Region | One of five Singapore regions (Central, North, North-East, East, West) used for location filtering. |
| Slug | The human-readable identifier in an event's public URL, generated at first publication and never changed. |
| Platform operator | A staff member with a separate operator account who uses the operator console. |
| Operator console | Minimal, separately authenticated pages for reviewing reports, hiding events and suspending accounts. |
| Report | A submission from any visitor flagging a listing for operator review. |
| Suspension | An operator action that prevents an account from signing in and hides all of its events until reinstatement. |
| SGT | Singapore Time (Asia/Singapore, UTC+8). |
| PDPA | Singapore's Personal Data Protection Act 2012. |
| The reference product | The existing ticketing website named in Section 1.4, used only as a functional design reference. |
| Ticket booking | The process of reserving or purchasing admission to an event; excluded from Phase 1. |
| SRS | Software Requirements Specification, defining system requirements and acceptance expectations. |

---

**End of document — Version 1.2 Draft**
