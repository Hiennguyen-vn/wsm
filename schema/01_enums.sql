-- Enum Types for PostgreSQL
-- These enum types provide type safety and validation for status and event type fields

-- Event types for stock events
CREATE TYPE stock_event_type AS ENUM (
    'IMPORT',
    'EXPORT',
    'TRANSFER',
    'ADJUSTMENT',
    'RETURN'
);

-- Status types for various entities
CREATE TYPE entity_status AS ENUM (
    'ACTIVE',
    'INACTIVE',
    'SUSPENDED',
    'DELETED'
);

-- Status types for stock events
CREATE TYPE stock_event_status AS ENUM (
    'PENDING',
    'CONFIRMED',
    'CANCELLED',
    'COMPLETED'
);

-- Warehouse types
CREATE TYPE warehouse_type AS ENUM (
    'MAIN',
    'DISTRIBUTION',
    'RETAIL',
    'TEMPORARY'
);

-- Partner types
CREATE TYPE partner_type AS ENUM (
    'SUPPLIER',
    'CUSTOMER',
    'BOTH'
);

-- Reservation status
CREATE TYPE reservation_status AS ENUM (
    'ACTIVE',
    'CANCELLED',
    'FULFILLED'
);
