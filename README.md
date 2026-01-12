# Warehouse Management System - Database Schema

Database schema cho hệ thống quản lý kho với PostgreSQL.

## Cấu trúc Schema

Schema được chia thành các file SQL riêng biệt để dễ quản lý:

- `00_init.sql` - Khởi tạo database (extensions, settings)
- `01_enums.sql` - Định nghĩa các enum types
- `02_tables.sql` - Định nghĩa tất cả các bảng
- `03_indexes.sql` - Tạo indexes cho performance
- `04_triggers.sql` - Triggers cho auto-update timestamps
- `05_views.sql` - Views cho các query thường dùng
- `06_functions.sql` - Functions cho business logic
- `99_drop_all.sql` - Script để drop toàn bộ schema (dùng với cẩn thận)
- `schema.sql` - File tổng hợp để chạy tất cả (sử dụng \i commands)

## Tạo Database Diagram

Để tạo hình ảnh ERD, sử dụng file `schema/database.dbml`:

1. Truy cập https://dbdiagram.io
2. Import file `database.dbml` hoặc paste nội dung
3. Diagram sẽ được render tự động
4. Export thành PNG/PDF nếu cần

Xem thêm hướng dẫn chi tiết trong `schema/generate_diagram.md`

## Cài đặt

### Tạo schema mới

```bash
# Kết nối PostgreSQL và chạy schema.sql
psql -U postgres -d your_database -f schema/schema.sql

# Hoặc chạy từng file riêng lẻ theo thứ tự
psql -U postgres -d your_database -f schema/00_init.sql
psql -U postgres -d your_database -f schema/01_enums.sql
# ... và các file khác
```

### Drop schema (cẩn thận - sẽ xóa hết dữ liệu)

```bash
psql -U postgres -d your_database -f schema/99_drop_all.sql
```

## Các cải thiện đã thực hiện

### 1. Sửa lỗi chính tả
- `passwork_hash` → `password_hash`
- `patner` → `partner`
- `curent_qty` → `current_qty`
- `reserver_qty` → `reserved_qty`
- `confim_at` → `confirmed_at`
- `discription` → `description`
- `create_at` → `created_at` (trong Product)
- `update_at` → `updated_at` (nhất quán)

### 2. Quan hệ User-Roles
- Tạo bảng `user_roles` để hỗ trợ quan hệ many-to-many giữa User và Roles

### 3. Constraints
- **NOT NULL**: Tất cả các field bắt buộc
- **CHECK**: Validation cho quantities >= 0, prices >= 0, business rules
- **UNIQUE**: Username, codes, SKUs, composite unique cho stock_balance
- **FOREIGN KEY**: Tất cả quan hệ đều có FK constraints với CASCADE/SET NULL phù hợp

### 4. Indexes
- Indexes cho tất cả foreign keys
- Unique indexes cho các field unique
- Composite indexes cho các query pattern thường dùng
- Partial indexes cho soft delete (WHERE deleted_at IS NULL)

### 5. Enum Types
- `stock_event_type`: IMPORT, EXPORT, TRANSFER, ADJUSTMENT, RETURN
- `entity_status`: ACTIVE, INACTIVE, SUSPENDED, DELETED
- `stock_event_status`: PENDING, CONFIRMED, CANCELLED, COMPLETED
- `warehouse_type`: MAIN, DISTRIBUTION, RETAIL, TEMPORARY
- `partner_type`: SUPPLIER, CUSTOMER, BOTH

### 6. Audit Fields
- Tất cả tables có `created_at` và `updated_at`
- Triggers tự động cập nhật `updated_at`
- `deleted_at` cho soft delete (nếu cần)

### 7. Data Types
- IDs: BIGSERIAL
- Quantities: DECIMAL(15,3)
- Prices: DECIMAL(15,2)
- Timestamps: TIMESTAMPTZ
- Text: VARCHAR với length limits hoặc TEXT

### 8. Views
- `stock_balance_with_available`: Tính available_qty tự động
- `active_products`: Products đang active
- `active_warehouses`: Warehouses đang active
- `active_users`: Users đang active

### 9. Functions
- `get_available_qty()`: Lấy số lượng available
- `validate_stock_event()`: Validate stock event trước khi confirm

## Các bảng chính

1. **users** - Quản lý người dùng
2. **roles** - Quản lý vai trò
3. **user_roles** - Quan hệ many-to-many User-Roles
4. **addresses** - Địa chỉ
5. **warehouses** - Kho hàng
6. **partners** - Đối tác (nhà cung cấp/khách hàng)
7. **categories** - Danh mục sản phẩm (hierarchical)
8. **products** - Sản phẩm
9. **stock_balance** - Tồn kho
10. **stock_events** - Sự kiện kho (nhập/xuất/chuyển)
11. **stock_event_items** - Chi tiết sự kiện kho

## Lưu ý

- Tất cả timestamps sử dụng TIMESTAMPTZ (với timezone)
- Soft delete được hỗ trợ qua `deleted_at` field
- Triggers tự động cập nhật `updated_at`
- Business logic validation được implement qua CHECK constraints và functions
- Composite unique constraint trên `stock_balance(warehouse_id, product_id)` đảm bảo một record duy nhất cho mỗi cặp warehouse-product
# wsm
