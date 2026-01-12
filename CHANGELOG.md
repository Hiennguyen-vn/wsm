# Changelog - Database Schema Improvements

## Version 2.0 - WMS Production Ready (Latest)

Các cải thiện quan trọng dựa trên review từ góc nhìn WMS thực tế. Xem chi tiết trong `IMPROVEMENTS.md`.

### 🎯 Cải thiện lớn

1. **Thêm Inventory Ledger** - Immutable audit trail, source of truth cho stock movements
2. **Thêm Reservations Table** - Quản lý reserved_qty chi tiết với reference đến orders/picking lists
3. **Cải thiện CHECK Constraints** - Ràng buộc nghiệp vụ chặt chẽ theo event_type (IMPORT, EXPORT, TRANSFER, ADJUSTMENT, RETURN)
4. **Cải thiện stock_event_items** - Thêm line_no, unique constraint, total_price thành generated column, optional location/lot/serial fields
5. **Sửa Partners Address** - Bỏ address field, thêm junction table partner_addresses (many-to-many)
6. **Tối ưu Indexes** - Composite indexes cho query patterns, partial indexes cho reservations

### 📝 Chi tiết thay đổi Version 2.0

- Thêm enum `reservation_status` (ACTIVE, CANCELLED, FULFILLED)
- Thêm bảng `reservations` với fields: warehouse_id, product_id, quantity, status, reference_type, reference_id
- Thêm bảng `inventory_ledger` với fields: stock_event_id, warehouse_id, product_id, qty_in, qty_out, unit_cost, posted_at
- Thêm bảng `partner_addresses` (junction table)
- Cải thiện CHECK constraints trong `stock_events`:
  - IMPORT: to_warehouse required, from_warehouse NULL
  - EXPORT: from_warehouse required, to_warehouse NULL
  - TRANSFER: both warehouses required, must differ, no partners
  - ADJUSTMENT: one warehouse only, no partners
  - RETURN: at least one warehouse
- `stock_event_items`: Thêm line_no, unique(stock_event_id, line_no), total_price GENERATED, optional location_id/lot_number/serial_number
- `partners`: Bỏ field address, thêm partner_addresses junction table
- Indexes mới: composite indexes cho stock_events, indexes cho reservations và ledger

---

## Version 1.0 - Initial Improvements

## Tổng quan các thay đổi

### 1. ✅ Sửa lỗi chính tả và naming inconsistencies

- `passwork_hash` → `password_hash` (users table)
- `patner` → `partner` (stock_events: from_partner_id, to_partner_id)
- `curent_qty` → `current_qty` (stock_balance)
- `reserver_qty` → `reserved_qty` (stock_balance)
- `confim_at` → `confirmed_at` (stock_events)
- `discription` → `description` (stock_events)
- `create_at` → `created_at` (products)
- `update_at` → `updated_at` (tất cả tables)

### 2. ✅ Tạo bảng user_roles

- Thêm bảng `user_roles` để hỗ trợ quan hệ many-to-many giữa User và Roles
- Composite primary key (user_id, role_id)
- Foreign keys với CASCADE delete

### 3. ✅ Constraints đã thêm

#### NOT NULL Constraints

- Tất cả các field bắt buộc đều có NOT NULL
- Username, password_hash, name trong users
- Codes, names trong các bảng chính
- Event_type, reference_code trong stock_events

#### CHECK Constraints

- `stock_balance.current_qty >= 0`
- `stock_balance.reserved_qty >= 0`
- `stock_balance.reserved_qty <= current_qty` (đảm bảo reserved không vượt quá current)
- `stock_event_items.quantity > 0`
- `stock_event_items.unit_price >= 0`
- `warehouses.capacity_area > 0`
- `products.cost_price >= 0`, `selling_price >= 0`
- `categories.id != parent_id` (tránh circular reference)
- Business logic cho stock_events (Version 1.0 - đã cải thiện trong Version 2.0)

#### UNIQUE Constraints

- `users.username`
- `warehouses.code`
- `products.sku`, `products.code`
- `partners.code`
- `categories.code`
- `roles.code`
- `stock_events.reference_code`
- `stock_balance(warehouse_id, product_id)` (composite)

### 4. ✅ Indexes đã tạo

#### Foreign Key Indexes

- Tất cả foreign keys đều có indexes

#### Unique Indexes

- Username, codes, SKUs (đã có UNIQUE constraint, indexes tự động)

#### Performance Indexes

- Status fields trên tất cả tables
- Event_type, status trên stock_events
- Composite indexes cho các query pattern:
  - `addresses(province_id, district_id, ward_id)`
  - `stock_balance(warehouse_id, product_id)`
- Partial indexes cho soft delete: `WHERE deleted_at IS NULL`
- Indexes cho timestamps thường query: `stock_events.created_at`

### 5. ✅ Enum Types (PostgreSQL)

- `stock_event_type`: IMPORT, EXPORT, TRANSFER, ADJUSTMENT, RETURN
- `entity_status`: ACTIVE, INACTIVE, SUSPENDED, DELETED
- `stock_event_status`: PENDING, CONFIRMED, CANCELLED, COMPLETED
- `warehouse_type`: MAIN, DISTRIBUTION, RETAIL, TEMPORARY
- `partner_type`: SUPPLIER, CUSTOMER, BOTH
- `reservation_status`: ACTIVE, CANCELLED, FULFILLED (Version 2.0)

### 6. ✅ Audit Fields

- Tất cả tables có `created_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP`
- Tất cả tables có `updated_at TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP`
- Triggers tự động cập nhật `updated_at` khi record được update
- Tables cần soft delete có `deleted_at TIMESTAMPTZ`

### 7. ✅ Data Types

- IDs: `BIGSERIAL` (auto-increment)
- Quantities: `DECIMAL(15,3)` (chính xác, không dùng FLOAT)
- Prices: `DECIMAL(15,2)`
- Timestamps: `TIMESTAMPTZ` (với timezone)
- Text fields: `VARCHAR` với length limits hoặc `TEXT`
- Status fields: Enum types thay vì VARCHAR

### 8. ✅ Views

- `stock_balance_with_available`: Tính available_qty = current_qty - reserved_qty
- `active_products`: Products với status = ACTIVE và deleted_at IS NULL
- `active_warehouses`: Warehouses với status = ACTIVE và deleted_at IS NULL
- `active_users`: Users với status = ACTIVE và deleted_at IS NULL

### 9. ✅ Functions

- `get_available_qty(warehouse_id, product_id)`: Lấy số lượng available
- `validate_stock_event(event_id)`: Validate stock event trước khi confirm (kiểm tra đủ stock cho export/transfer)

### 10. ✅ Cấu trúc tối ưu

- Composite unique constraint trên `stock_balance(warehouse_id, product_id)`
- Indexes cho `categories.parent_id` (hierarchical queries)
- Indexes cho address fields (province_id, district_id, ward_id)
- Proper CASCADE/SET NULL cho foreign keys

## Files đã tạo

1. `schema/00_init.sql` - Initialization
2. `schema/01_enums.sql` - Enum type definitions
3. `schema/02_tables.sql` - Table definitions với tất cả corrections
4. `schema/03_indexes.sql` - Index definitions
5. `schema/04_triggers.sql` - Triggers cho auto-update timestamps
6. `schema/05_views.sql` - Views cho common queries
7. `schema/06_functions.sql` - Business logic functions
8. `schema/99_drop_all.sql` - Drop script (cẩn thận!)
9. `schema/schema.sql` - Master file để run tất cả
10. `schema/database.dbml` - DBML file cho dbdiagram.io
11. `schema/database_diagram.md` - Mermaid diagram
12. `README.md` - Documentation
13. `CHANGELOG.md` - This file
14. `IMPROVEMENTS.md` - Detailed improvements documentation (Version 2.0)

## Notes

- Schema sử dụng PostgreSQL-specific features (ENUM types, TIMESTAMPTZ, GENERATED columns)
- Tất cả timestamps được set với timezone (UTC recommended)
- Soft delete được implement qua `deleted_at` field
- Triggers tự động maintain `updated_at` timestamps
- Business logic validation được implement qua CHECK constraints và functions
- Version 2.0: Ledger-first architecture được khuyến nghị cho production