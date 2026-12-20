-- =====================================================================
-- qa_portfolio reference database: schema
-- Run: psql -d qa_portfolio -f sql/01_schema.sql -f sql/02_seed.sql
-- Re-runnable: drops and recreates all tables.
-- =====================================================================

DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS products;

-- Products sold on SauceDemo (expected data for UI checks)
CREATE TABLE products (
    id        SERIAL PRIMARY KEY,
    name      VARCHAR(100)   NOT NULL UNIQUE,
    price     NUMERIC(10, 2) NOT NULL CHECK (price >= 0),
    category  VARCHAR(50)    NOT NULL,
    active    BOOLEAN        NOT NULL DEFAULT TRUE
);

-- SauceDemo test users
CREATE TABLE users (
    id        SERIAL PRIMARY KEY,
    username  VARCHAR(50) NOT NULL UNIQUE,
    user_type VARCHAR(30) NOT NULL,
    locked    BOOLEAN     NOT NULL DEFAULT FALSE
);

-- Orders placed through checkout
CREATE TABLE orders (
    id          SERIAL PRIMARY KEY,
    user_id     INT            NOT NULL REFERENCES users (id),
    order_date  DATE           NOT NULL,
    status      VARCHAR(20)    NOT NULL CHECK (status IN ('PLACED', 'SHIPPED', 'DELIVERED', 'CANCELLED')),
    item_total  NUMERIC(10, 2) NOT NULL,
    tax         NUMERIC(10, 2) NOT NULL,
    total       NUMERIC(10, 2) NOT NULL
);

-- Order lines. Loaded from a legacy import, so order_id has NO foreign key:
-- referential integrity is checked by the test suite instead (DB-05).
CREATE TABLE order_items (
    id          SERIAL PRIMARY KEY,
    order_id    INT            NOT NULL,
    product_id  INT            NOT NULL REFERENCES products (id),
    qty         INT            NOT NULL CHECK (qty > 0),
    unit_price  NUMERIC(10, 2) NOT NULL
);

-- Bookings created through the Restful-Booker API, stored here so
-- API data can be cross-checked with SQL (DB-03)
CREATE TABLE bookings (
    id               SERIAL PRIMARY KEY,
    api_booking_id   INT          NOT NULL UNIQUE,
    firstname        VARCHAR(50)  NOT NULL,
    lastname         VARCHAR(50)  NOT NULL,
    total_price      INT          NOT NULL,
    deposit_paid     BOOLEAN      NOT NULL,
    checkin          DATE         NOT NULL,
    checkout         DATE         NOT NULL,
    additional_needs VARCHAR(100),
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_orders_user ON orders (user_id);
CREATE INDEX idx_order_items_order ON order_items (order_id);
