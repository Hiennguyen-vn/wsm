-- Drop all schema objects in reverse order
-- Use with caution - this will delete all data and schema objects

-- Drop views
DROP VIEW IF EXISTS stock_balance_with_available CASCADE;
DROP VIEW IF EXISTS active_products CASCADE;
DROP VIEW IF EXISTS active_warehouses CASCADE;
DROP VIEW IF EXISTS active_users CASCADE;

-- Drop functions
DROP FUNCTION IF EXISTS update_updated_at_column() CASCADE;
DROP FUNCTION IF EXISTS get_available_qty(BIGINT, BIGINT) CASCADE;
DROP FUNCTION IF EXISTS validate_stock_event(BIGINT) CASCADE;

-- Drop tables (in reverse dependency order)
DROP TABLE IF EXISTS inventory_ledger CASCADE;
DROP TABLE IF EXISTS reservations CASCADE;
DROP TABLE IF EXISTS stock_event_items CASCADE;
DROP TABLE IF EXISTS stock_events CASCADE;
DROP TABLE IF EXISTS stock_balance CASCADE;
DROP TABLE IF EXISTS products CASCADE;
DROP TABLE IF EXISTS categories CASCADE;
DROP TABLE IF EXISTS warehouses CASCADE;
DROP TABLE IF EXISTS partner_addresses CASCADE;
DROP TABLE IF EXISTS partners CASCADE;
DROP TABLE IF EXISTS user_roles CASCADE;
DROP TABLE IF EXISTS users CASCADE;
DROP TABLE IF EXISTS roles CASCADE;
DROP TABLE IF EXISTS addresses CASCADE;

-- Drop enum types
DROP TYPE IF EXISTS stock_event_type CASCADE;
DROP TYPE IF EXISTS entity_status CASCADE;
DROP TYPE IF EXISTS stock_event_status CASCADE;
DROP TYPE IF EXISTS warehouse_type CASCADE;
DROP TYPE IF EXISTS partner_type CASCADE;
DROP TYPE IF EXISTS reservation_status CASCADE;