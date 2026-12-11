-- Minimal owner record for events. M2 extends it.
CREATE TABLE user_account (
    id            BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email         VARCHAR(254) NOT NULL UNIQUE,
    display_name  TEXT         NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE event (
    id                       BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    owner_id                 BIGINT       NOT NULL REFERENCES user_account (id),
    category_id              BIGINT       REFERENCES category (id),
    slug                     TEXT         UNIQUE,
    status                   TEXT         NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'PUBLISHED')),

    title                    VARCHAR(150) NOT NULL,
    summary                  VARCHAR(300),
    description_html         TEXT,
    description_text         TEXT,

    start_at                 TIMESTAMPTZ,
    end_at                   TIMESTAMPTZ,
    time_zone                TEXT         NOT NULL DEFAULT 'Asia/Singapore',

    venue_name               VARCHAR(150),
    venue_address            VARCHAR(300),
    region                   TEXT         CHECK (region IN ('CENTRAL', 'NORTH', 'NORTH_EAST', 'EAST', 'WEST')),

    organiser_name           TEXT,
    organiser_email          VARCHAR(254),
    organiser_email_public   BOOLEAN      NOT NULL DEFAULT FALSE,
    admission_info           TEXT,
    accessibility_info       TEXT,

    operator_hidden_at       TIMESTAMPTZ,
    operator_hidden_by       BIGINT,       -- operator table arrives in M6
    operator_hide_reason     TEXT,
    suspension_hidden        BOOLEAN      NOT NULL DEFAULT FALSE,

    publish_acknowledged_at  TIMESTAMPTZ,
    first_published_at       TIMESTAMPTZ,
    last_published_at        TIMESTAMPTZ,
    created_at               TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at               TIMESTAMPTZ  NOT NULL DEFAULT now(),
    version                  BIGINT       NOT NULL DEFAULT 0,

    CHECK (end_at > start_at),
    CHECK (status <> 'PUBLISHED' OR num_nulls(
        category_id, slug, description_html, description_text, start_at, end_at,
        venue_name, venue_address, region, organiser_name,
        publish_acknowledged_at, first_published_at, last_published_at) = 0)
);

CREATE INDEX event_owner_idx     ON event (owner_id);
CREATE INDEX event_category_idx  ON event (category_id);
CREATE INDEX event_region_idx    ON event (region);
CREATE INDEX event_start_idx     ON event (start_at, id);
CREATE INDEX event_end_idx       ON event (end_at, id);
CREATE INDEX event_published_idx ON event (first_published_at DESC, id);
