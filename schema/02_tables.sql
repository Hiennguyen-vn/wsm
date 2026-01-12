-- Database Schema for Warehouse Management System
-- All tables with corrected naming, proper data types, and constraints

-- Address table
CREATE TABLE addresses (
    address_id BIGSERIAL PRIMARY KEY,
    province_id INTEGER NOT NULL,
    district_id INTEGER NOT NULL,
    ward_id INTEGER NOT NULL,
    detail VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Roles table
CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Users table (corrected: passwork_hash → password_hash, update_at → updated_at)
-- Added keycloak_id for OAuth2/Keycloak integration (Hybrid mode)
CREATE TABLE users (
    unique_id BIGSERIAL PRIMARY KEY,
    keycloak_id VARCHAR(255) UNIQUE, -- External ID from Keycloak for OAuth2 sync
    name VARCHAR(255) NOT NULL,
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255), -- Nullable when using Keycloak-only auth
    email VARCHAR(255),
    status entity_status NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMPTZ
);

-- User-Roles junction table (many-to-many relationship)
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL REFERENCES users(unique_id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, role_id)
);

-- Partners table (corrected: patner → partner, address → address_id)
CREATE TABLE partners (
    id BIGSERIAL PRIMARY KEY,
    type partner_type NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    contact_name VARCHAR(255),
    phone VARCHAR(50),
    email VARCHAR(255),
    tax_code VARCHAR(50),
    status entity_status NOT NULL DEFAULT 'ACTIVE',
    bank_id VARCHAR(100),
    bank_account VARCHAR(100),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMPTZ
);

-- Partner addresses junction table (many-to-many: partners can have multiple addresses)
CREATE TABLE partner_addresses (
    partner_id BIGINT NOT NULL REFERENCES partners(id) ON DELETE CASCADE,
    address_id BIGINT NOT NULL REFERENCES addresses(address_id) ON DELETE CASCADE,
    is_default BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (partner_id, address_id)
);

-- Warehouses table (corrected: update_at → updated_at, manager_id FK)
CREATE TABLE warehouses (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    address_id BIGINT REFERENCES addresses(address_id) ON DELETE SET NULL,
    type warehouse_type NOT NULL,
    status entity_status NOT NULL DEFAULT 'ACTIVE',
    manager_id BIGINT REFERENCES users(unique_id) ON DELETE SET NULL,
    capacity_area DECIMAL(15,2) NOT NULL CHECK (capacity_area > 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMPTZ
);

-- Categories table (self-referencing for hierarchy)
CREATE TABLE categories (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    status entity_status NOT NULL DEFAULT 'ACTIVE',
    parent_id BIGINT REFERENCES categories(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMPTZ,
    -- Prevent circular references (a category cannot be its own parent)
    CONSTRAINT no_self_parent CHECK (id != parent_id)
);

-- Products table (corrected: create_at → created_at, update_at → updated_at)
-- Added min_stock_level for Low Stock Alert (UC13)
CREATE TABLE products (
    id BIGSERIAL PRIMARY KEY,
    sku VARCHAR(100) NOT NULL UNIQUE,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    unit VARCHAR(50) NOT NULL,
    category_id BIGINT NOT NULL REFERENCES categories(id) ON DELETE RESTRICT,
    cost_price DECIMAL(15,2) NOT NULL CHECK (cost_price >= 0),
    selling_price DECIMAL(15,2) NOT NULL CHECK (selling_price >= 0),
    min_stock_level DECIMAL(15,3) NOT NULL DEFAULT 0 CHECK (min_stock_level >= 0), -- For low stock alerts
    status entity_status NOT NULL DEFAULT 'ACTIVE',
    description TEXT,
    image_url VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMPTZ
);

-- Stock balance table (corrected: curent_qty → current_qty, reserver_qty → reserved_qty, update_at → updated_at)
CREATE TABLE stock_balance (
    id BIGSERIAL PRIMARY KEY,
    warehouse_id BIGINT NOT NULL REFERENCES warehouses(id) ON DELETE CASCADE,
    product_id BIGINT NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    current_qty DECIMAL(15,3) NOT NULL DEFAULT 0 CHECK (current_qty >= 0),
    reserved_qty DECIMAL(15,3) NOT NULL DEFAULT 0 CHECK (reserved_qty >= 0),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    -- Ensure one balance record per warehouse-product combination
    UNIQUE (warehouse_id, product_id),
    -- Ensure reserved quantity doesn't exceed current quantity
    CONSTRAINT reserved_not_exceed_current CHECK (reserved_qty <= current_qty)
);

-- Stock events table (corrected: patner → partner, confim_at → confirmed_at, discription → description, update_at → updated_at)
-- Improved CHECK constraints for business logic by event type
CREATE TABLE stock_events (
    id BIGSERIAL PRIMARY KEY,
    reference_code VARCHAR(100) NOT NULL UNIQUE,
    event_type stock_event_type NOT NULL,
    from_warehouse_id BIGINT REFERENCES warehouses(id) ON DELETE SET NULL,
    to_warehouse_id BIGINT REFERENCES warehouses(id) ON DELETE SET NULL,
    from_partner_id BIGINT REFERENCES partners(id) ON DELETE SET NULL,
    to_partner_id BIGINT REFERENCES partners(id) ON DELETE SET NULL,
    status stock_event_status NOT NULL DEFAULT 'PENDING',
    created_by BIGINT NOT NULL REFERENCES users(unique_id) ON DELETE RESTRICT,
    confirmed_by BIGINT REFERENCES users(unique_id) ON DELETE SET NULL,
    confirmed_at TIMESTAMPTZ,
    description TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    -- IMPORT: must have to_warehouse_id, typically has from_partner_id, from_warehouse_id must be NULL
    CONSTRAINT import_rules CHECK (
        event_type != 'IMPORT' OR (
            to_warehouse_id IS NOT NULL AND
            from_warehouse_id IS NULL
        )
    ),
    -- EXPORT: must have from_warehouse_id, typically has to_partner_id, to_warehouse_id must be NULL
    CONSTRAINT export_rules CHECK (
        event_type != 'EXPORT' OR (
            from_warehouse_id IS NOT NULL AND
            to_warehouse_id IS NULL
        )
    ),
    -- TRANSFER: must have both from and to warehouse, they must be different, no partners
    CONSTRAINT transfer_rules CHECK (
        event_type != 'TRANSFER' OR (
            from_warehouse_id IS NOT NULL AND
            to_warehouse_id IS NOT NULL AND
            from_warehouse_id != to_warehouse_id AND
            from_partner_id IS NULL AND
            to_partner_id IS NULL
        )
    ),
    -- ADJUSTMENT: must have exactly one warehouse (from OR to, but not both), no partners
    CONSTRAINT adjustment_rules CHECK (
        event_type != 'ADJUSTMENT' OR (
            (from_warehouse_id IS NOT NULL AND to_warehouse_id IS NULL) OR
            (from_warehouse_id IS NULL AND to_warehouse_id IS NOT NULL)
        ) AND (
            from_partner_id IS NULL AND
            to_partner_id IS NULL
        )
    ),
    -- RETURN: has warehouse and may have partner (flexible, but at least one warehouse)
    CONSTRAINT return_rules CHECK (
        event_type != 'RETURN' OR (
            from_warehouse_id IS NOT NULL OR
            to_warehouse_id IS NOT NULL
        )
    )
);

-- Stock event items table
-- Added line_no for ordering and uniqueness, total_price as generated column
CREATE TABLE stock_event_items (
    id BIGSERIAL PRIMARY KEY,
    stock_event_id BIGINT NOT NULL REFERENCES stock_events(id) ON DELETE CASCADE,
    line_no INTEGER NOT NULL,
    product_id BIGINT NOT NULL REFERENCES products(id) ON DELETE RESTRICT,
    quantity DECIMAL(15,3) NOT NULL CHECK (quantity > 0),
    unit_price DECIMAL(15,2) NOT NULL CHECK (unit_price >= 0),
    -- total_price is computed, stored for snapshot/audit purposes
    -- Using generated column (PostgreSQL 12+)
    total_price DECIMAL(15,2) GENERATED ALWAYS AS (quantity * unit_price) STORED,
    location_id VARCHAR(100), -- Optional: for future location/bin tracking
    lot_number VARCHAR(100), -- Optional: for lot/batch tracking
    serial_number VARCHAR(100), -- Optional: for serial tracking
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    -- Ensure one product per line in each event (or use line_no as unique identifier)
    UNIQUE (stock_event_id, line_no)
);
