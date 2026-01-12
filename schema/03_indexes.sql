-- Indexes for performance optimization
-- Foreign keys automatically get indexes in PostgreSQL, but we add explicit ones for clarity
-- and additional indexes for common query patterns

-- Address indexes
CREATE INDEX idx_addresses_province ON addresses(province_id);
CREATE INDEX idx_addresses_district ON addresses(district_id);
CREATE INDEX idx_addresses_ward ON addresses(ward_id);
CREATE INDEX idx_addresses_location ON addresses(province_id, district_id, ward_id);

-- User indexes
CREATE INDEX idx_users_username ON users(username); -- Already unique, but explicit
CREATE INDEX idx_users_keycloak_id ON users(keycloak_id) WHERE keycloak_id IS NOT NULL;
CREATE INDEX idx_users_email ON users(email) WHERE email IS NOT NULL;
CREATE INDEX idx_users_status ON users(status);
CREATE INDEX idx_users_deleted_at ON users(deleted_at) WHERE deleted_at IS NULL;

-- User-Roles indexes
CREATE INDEX idx_user_roles_user_id ON user_roles(user_id);
CREATE INDEX idx_user_roles_role_id ON user_roles(role_id);

-- Partner addresses indexes
CREATE INDEX idx_partner_addresses_partner_id ON partner_addresses(partner_id);
CREATE INDEX idx_partner_addresses_address_id ON partner_addresses(address_id);
CREATE INDEX idx_partner_addresses_default ON partner_addresses(partner_id, is_default) WHERE is_default = TRUE;

-- Role indexes
CREATE INDEX idx_roles_code ON roles(code); -- Already unique

-- Partner indexes
CREATE INDEX idx_partners_code ON partners(code); -- Already unique
CREATE INDEX idx_partners_type ON partners(type);
CREATE INDEX idx_partners_status ON partners(status);
CREATE INDEX idx_partners_deleted_at ON partners(deleted_at) WHERE deleted_at IS NULL;

-- Warehouse indexes
CREATE INDEX idx_warehouses_code ON warehouses(code); -- Already unique
CREATE INDEX idx_warehouses_address_id ON warehouses(address_id);
CREATE INDEX idx_warehouses_manager_id ON warehouses(manager_id);
CREATE INDEX idx_warehouses_type ON warehouses(type);
CREATE INDEX idx_warehouses_status ON warehouses(status);
CREATE INDEX idx_warehouses_deleted_at ON warehouses(deleted_at) WHERE deleted_at IS NULL;

-- Category indexes
CREATE INDEX idx_categories_code ON categories(code); -- Already unique
CREATE INDEX idx_categories_parent_id ON categories(parent_id);
CREATE INDEX idx_categories_status ON categories(status);
CREATE INDEX idx_categories_deleted_at ON categories(deleted_at) WHERE deleted_at IS NULL;

-- Product indexes
CREATE INDEX idx_products_sku ON products(sku); -- Already unique
CREATE INDEX idx_products_code ON products(code); -- Already unique
CREATE INDEX idx_products_category_id ON products(category_id);
CREATE INDEX idx_products_status ON products(status);
CREATE INDEX idx_products_deleted_at ON products(deleted_at) WHERE deleted_at IS NULL;

-- Stock balance indexes
-- Composite unique index is already defined in table creation
CREATE INDEX idx_stock_balance_warehouse_id ON stock_balance(warehouse_id);
CREATE INDEX idx_stock_balance_product_id ON stock_balance(product_id);
CREATE INDEX idx_stock_balance_warehouse_product ON stock_balance(warehouse_id, product_id); -- For lookups

-- Stock event indexes
CREATE INDEX idx_stock_events_reference_code ON stock_events(reference_code); -- Already unique
CREATE INDEX idx_stock_events_event_type ON stock_events(event_type);
CREATE INDEX idx_stock_events_status ON stock_events(status);
CREATE INDEX idx_stock_events_from_warehouse_id ON stock_events(from_warehouse_id);
CREATE INDEX idx_stock_events_to_warehouse_id ON stock_events(to_warehouse_id);
CREATE INDEX idx_stock_events_from_partner_id ON stock_events(from_partner_id);
CREATE INDEX idx_stock_events_to_partner_id ON stock_events(to_partner_id);
CREATE INDEX idx_stock_events_created_by ON stock_events(created_by);
CREATE INDEX idx_stock_events_confirmed_by ON stock_events(confirmed_by);
CREATE INDEX idx_stock_events_created_at ON stock_events(created_at);
-- Composite indexes for common query patterns
CREATE INDEX idx_stock_events_type_created ON stock_events(event_type, created_at);
CREATE INDEX idx_stock_events_from_warehouse_created ON stock_events(from_warehouse_id, created_at);
CREATE INDEX idx_stock_events_to_warehouse_created ON stock_events(to_warehouse_id, created_at);

-- Stock event items indexes
CREATE INDEX idx_stock_event_items_stock_event_id ON stock_event_items(stock_event_id);
CREATE INDEX idx_stock_event_items_product_id ON stock_event_items(product_id);
CREATE UNIQUE INDEX idx_stock_event_items_line_unique ON stock_event_items(stock_event_id, line_no);
CREATE INDEX idx_stock_event_items_location ON stock_event_items(location_id) WHERE location_id IS NOT NULL;
CREATE INDEX idx_stock_event_items_lot ON stock_event_items(lot_number) WHERE lot_number IS NOT NULL;

-- Reservations indexes
CREATE INDEX idx_reservations_warehouse_id ON reservations(warehouse_id);
CREATE INDEX idx_reservations_product_id ON reservations(product_id);
CREATE INDEX idx_reservations_status ON reservations(status);
CREATE INDEX idx_reservations_reference ON reservations(reference_type, reference_id);
CREATE INDEX idx_reservations_active ON reservations(warehouse_id, product_id, status) WHERE status = 'ACTIVE';
CREATE INDEX idx_reservations_created_by ON reservations(created_by);

-- Inventory ledger indexes
CREATE INDEX idx_inventory_ledger_stock_event_id ON inventory_ledger(stock_event_id);
CREATE INDEX idx_inventory_ledger_warehouse_id ON inventory_ledger(warehouse_id);
CREATE INDEX idx_inventory_ledger_product_id ON inventory_ledger(product_id);
CREATE INDEX idx_inventory_ledger_posted_at ON inventory_ledger(posted_at);
CREATE INDEX idx_inventory_ledger_warehouse_product ON inventory_ledger(warehouse_id, product_id, posted_at);
CREATE INDEX idx_inventory_ledger_posted_by ON inventory_ledger(posted_by);