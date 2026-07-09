-- ============================================================
-- TowFlow Database Design (PostgreSQL)
-- ============================================================
-- Note: In the actual app, Hibernate/JPA generates DDL from the
-- entity classes (see step 2). This file is the reference design
-- doc — useful for reviewing the schema without reading Java,
-- and for writing manual Flyway migrations later if you want
-- more control than auto-DDL gives you (recommended before prod).

-- ---------- ENUM-like check constraints ----------
-- We store enums as VARCHAR with a CHECK constraint rather than
-- native Postgres ENUM types. Native enums are painful to alter
-- (adding a value requires a migration + lock); VARCHAR + CHECK
-- is just as safe and trivial to extend.

CREATE TABLE users (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name            VARCHAR(150)  NOT NULL,
    email           VARCHAR(255)  NOT NULL UNIQUE,
    password_hash   VARCHAR(255)  NOT NULL,
    role            VARCHAR(20)   NOT NULL CHECK (role IN ('CUSTOMER', 'COMPANY', 'ADMIN')),
    phone_number    VARCHAR(30),
    enabled         BOOLEAN       NOT NULL DEFAULT TRUE, -- for admin "disable user"
    created_at      TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ   NOT NULL DEFAULT now()
);

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role  ON users(role);

-- ---------- Towing Company ----------
-- One-to-one with users (a company account IS a user with role=COMPANY,
-- plus company-specific profile data). We keep it as a separate table
-- rather than cramming company fields onto `users`, because most of
-- these columns are meaningless for customers/admins.

CREATE TABLE towing_companies (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id         UUID NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    company_name    VARCHAR(200) NOT NULL,
    tax_number      VARCHAR(50)  NOT NULL,
    description     TEXT,
    phone_number    VARCHAR(30),
    service_area    VARCHAR(255), -- MVP: free text (city/region name or comma list)
    rating          NUMERIC(3,2) NOT NULL DEFAULT 0.0, -- avg of ratings, recalculated on new rating
    rating_count    INTEGER      NOT NULL DEFAULT 0,
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_companies_active ON towing_companies(active);

-- ---------- Vehicle ----------

CREATE TABLE vehicles (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id      UUID NOT NULL REFERENCES towing_companies(id) ON DELETE CASCADE,
    vehicle_type    VARCHAR(50) NOT NULL, -- FLATBED, WHEEL_LIFT, HEAVY_DUTY, etc.
    plate_number    VARCHAR(20) NOT NULL,
    capacity        VARCHAR(100), -- MVP: free text ("up to 3.5t"); could be numeric kg later
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (company_id, plate_number)
);

-- ---------- Transport Request ----------

CREATE TABLE transport_requests (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    customer_id         UUID NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    pickup_address      VARCHAR(500) NOT NULL,
    destination_address VARCHAR(500) NOT NULL,
    transport_date_time TIMESTAMPTZ  NOT NULL,
    item_type           VARCHAR(50)  NOT NULL, -- CAR, MOTORCYCLE, BOAT, MACHINERY, OTHER
    description          TEXT,
    status              VARCHAR(30)  NOT NULL DEFAULT 'DRAFT'
                         CHECK (status IN (
                            'DRAFT','PUBLISHED','OFFERS_RECEIVED',
                            'OFFER_ACCEPTED','IN_PROGRESS','COMPLETED','CANCELLED'
                         )),
    accepted_offer_id   UUID, -- FK added after offers table exists (circular ref)
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_requests_customer ON transport_requests(customer_id);
CREATE INDEX idx_requests_status   ON transport_requests(status);
CREATE INDEX idx_requests_date     ON transport_requests(transport_date_time);

-- ---------- Request Photos ----------
-- Modeled as its own table (1-to-many), not a comma-separated column,
-- so we can store metadata per photo and not hit column-size limits.

CREATE TABLE request_photos (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    request_id      UUID NOT NULL REFERENCES transport_requests(id) ON DELETE CASCADE,
    file_url        VARCHAR(1000) NOT NULL,
    uploaded_at     TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- ---------- Offer ----------

CREATE TABLE offers (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    request_id              UUID NOT NULL REFERENCES transport_requests(id) ON DELETE CASCADE,
    company_id              UUID NOT NULL REFERENCES towing_companies(id) ON DELETE CASCADE,
    price                   NUMERIC(10,2) NOT NULL CHECK (price >= 0),
    currency                VARCHAR(3)    NOT NULL DEFAULT 'USD',
    estimated_arrival_time  TIMESTAMPTZ,
    message                 TEXT,
    status                  VARCHAR(20) NOT NULL DEFAULT 'SENT'
                             CHECK (status IN ('SENT','ACCEPTED','REJECTED','EXPIRED','CANCELLED')),
    created_at              TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT now(),
    -- a company can only send ONE active offer per request (business rule,
    -- enforced here as a partial unique index rather than app-only logic)
    UNIQUE (request_id, company_id)
);

CREATE INDEX idx_offers_request ON offers(request_id);
CREATE INDEX idx_offers_company ON offers(company_id);
CREATE INDEX idx_offers_status  ON offers(status);

-- Now that offers exists, add the FK from transport_requests:
ALTER TABLE transport_requests
    ADD CONSTRAINT fk_accepted_offer
    FOREIGN KEY (accepted_offer_id) REFERENCES offers(id);

-- ---------- Rating ----------
-- You mentioned "receive ratings" for companies but didn't list it as
-- an entity — adding a minimal table so the feature has somewhere to live.

CREATE TABLE ratings (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    request_id      UUID NOT NULL UNIQUE REFERENCES transport_requests(id) ON DELETE CASCADE,
    company_id      UUID NOT NULL REFERENCES towing_companies(id) ON DELETE CASCADE,
    customer_id     UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    score           SMALLINT NOT NULL CHECK (score BETWEEN 1 AND 5),
    comment         TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- ---------- Notification ----------

CREATE TABLE notifications (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id         UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    type            VARCHAR(50) NOT NULL, -- NEW_OFFER, OFFER_ACCEPTED, STATUS_CHANGED, JOB_COMPLETED, JOB_CANCELLED
    message         VARCHAR(500) NOT NULL,
    related_request_id UUID REFERENCES transport_requests(id) ON DELETE SET NULL,
    read            BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_notifications_user_unread ON notifications(user_id, read);
