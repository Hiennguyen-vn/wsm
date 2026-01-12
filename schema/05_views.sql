-- Views for common queries and computed values

-- View for stock balance with available quantity
CREATE OR REPLACE VIEW stock_balance_with_available AS
SELECT 
    id,
    warehouse_id,
    product_id,
    current_qty,
    reserved_qty,
    (current_qty - reserved_qty) AS available_qty,
    updated_at
FROM stock_balance;

-- View for active products (soft delete support)
CREATE OR REPLACE VIEW active_products AS
SELECT 
    id,
    sku,
    code,
    name,
    unit,
    category_id,
    cost_price,
    selling_price,
    description,
    image_url,
    created_at,
    updated_at
FROM products
WHERE status = 'ACTIVE' AND deleted_at IS NULL;

-- View for active warehouses
CREATE OR REPLACE VIEW active_warehouses AS
SELECT 
    id,
    code,
    name,
    address_id,
    type,
    manager_id,
    capacity_area,
    created_at,
    updated_at
FROM warehouses
WHERE status = 'ACTIVE' AND deleted_at IS NULL;

-- View for active users
CREATE OR REPLACE VIEW active_users AS
SELECT 
    unique_id,
    name,
    username,
    status,
    created_at,
    updated_at
FROM users
WHERE status = 'ACTIVE' AND deleted_at IS NULL;
