-- Flyway Migration V1: Initial Schema
-- This file should match the schema files in /schema directory

-- Create custom types/enums
DO $$ BEGIN
    CREATE TYPE entity_status AS ENUM ('ACTIVE', 'INACTIVE', 'SUSPENDED', 'DELETED');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

DO $$ BEGIN
    CREATE TYPE stock_event_type AS ENUM ('IMPORT', 'EXPORT', 'TRANSFER', 'ADJUSTMENT', 'RETURN');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

DO $$ BEGIN
    CREATE TYPE stock_event_status AS ENUM ('PENDING', 'CONFIRMED', 'CANCELLED', 'COMPLETED');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

DO $$ BEGIN
    CREATE TYPE warehouse_type AS ENUM ('MAIN', 'DISTRIBUTION', 'RETAIL', 'TEMPORARY');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

DO $$ BEGIN
    CREATE TYPE partner_type AS ENUM ('SUPPLIER', 'CUSTOMER', 'BOTH');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

DO $$ BEGIN
    CREATE TYPE reservation_status AS ENUM ('ACTIVE', 'CANCELLED', 'FULFILLED');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

-- Include schema from main schema files
-- Note: Copy content from schema/02_tables.sql here for production deployment
