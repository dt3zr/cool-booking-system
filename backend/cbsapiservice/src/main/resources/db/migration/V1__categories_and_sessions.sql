-- Controlled category taxonomy (SRS §7.4)
CREATE TABLE category (
    id            BIGINT  GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    key           TEXT    NOT NULL UNIQUE,
    label         TEXT    NOT NULL UNIQUE,
    display_order INTEGER NOT NULL UNIQUE,
    active        BOOLEAN NOT NULL DEFAULT TRUE
);

INSERT INTO category (key, label, display_order) VALUES
    ('concert',              'Concert',                      10),
    ('theatre',              'Theatre',                      20),
    ('musical',              'Musical',                      30),
    ('comedy',               'Comedy',                       40),
    ('sports',               'Sports',                       50),
    ('dance',                'Dance',                        60),
    ('orchestra-classical',  'Orchestra / Classical Music',  70),
    ('family-entertainment', 'Family Entertainment',         80),
    ('art-exhibition',       'Art / Exhibition',             90),
    ('lifestyle-leisure',    'Lifestyle / Leisure',         100),
    ('workshops-education',  'Workshops / Education',       110),
    ('other',                'Other',                       120);

-- Spring Session JDBC (schema-postgresql.sql from spring-session-jdbc 4.2.0)
CREATE TABLE SPRING_SESSION (
	PRIMARY_ID CHAR(36) NOT NULL,
	SESSION_ID CHAR(36) NOT NULL,
	CREATION_TIME BIGINT NOT NULL,
	LAST_ACCESS_TIME BIGINT NOT NULL,
	MAX_INACTIVE_INTERVAL INT NOT NULL,
	EXPIRY_TIME BIGINT NOT NULL,
	PRINCIPAL_NAME VARCHAR(100),
	CONSTRAINT SPRING_SESSION_PK PRIMARY KEY (PRIMARY_ID)
);

CREATE UNIQUE INDEX SPRING_SESSION_IX1 ON SPRING_SESSION (SESSION_ID);
CREATE INDEX SPRING_SESSION_IX2 ON SPRING_SESSION (EXPIRY_TIME);
CREATE INDEX SPRING_SESSION_IX3 ON SPRING_SESSION (PRINCIPAL_NAME);

CREATE TABLE SPRING_SESSION_ATTRIBUTES (
	SESSION_PRIMARY_ID CHAR(36) NOT NULL,
	ATTRIBUTE_NAME VARCHAR(200) NOT NULL,
	ATTRIBUTE_BYTES BYTEA NOT NULL,
	CONSTRAINT SPRING_SESSION_ATTRIBUTES_PK PRIMARY KEY (SESSION_PRIMARY_ID, ATTRIBUTE_NAME),
	CONSTRAINT SPRING_SESSION_ATTRIBUTES_FK FOREIGN KEY (SESSION_PRIMARY_ID) REFERENCES SPRING_SESSION(PRIMARY_ID) ON DELETE CASCADE
);
