# Database Schema Improvements - WMS Production Ready

Tài liệu này mô tả các cải thiện đã thực hiện dựa trên review từ góc nhìn WMS thực tế.

## Tổng quan

Schema đã được cải thiện để đáp ứng các yêu cầu thực tế của hệ thống quản lý kho, tập trung vào:
- Tránh sai lệch tồn kho
- Truy vết đầy đủ
- Hiệu năng khi dữ liệu lớn
- Ràng buộc nghiệp vụ chặt chẽ

## Các cải thiện chính

### 1. ✅ Thêm bảng Reservations

**Vấn đề:** `reserved_qty` trong `stock_balance` không có nguồn gốc rõ ràng.

**Giải pháp:** Thêm bảng `reservations` để track chi tiết:
- Quản lý reserved quantities từ sales orders, picking lists, production orders
- Status: ACTIVE, CANCELLED, FULFILLED
- Reference type và reference_id để link với đơn hàng/request
- Khi tạo reservation → tăng `reserved_qty`
- Khi fulfill/cancel → giảm `reserved_qty`

**File:** `schema/02_tables.sql` - Table `reservations`

### 2. ✅ Thêm Inventory Ledger (Sổ cái tồn kho)

**Vấn đề:** `stock_balance` dễ bị sai lệch do race condition, không có audit trail.

**Giải pháp:** 
- Thêm bảng `inventory_ledger` - immutable audit trail
- Mỗi stock movement được ghi vào ledger với `qty_in` hoặc `qty_out`
- `stock_balance` là cached aggregate, có thể rebuild từ ledger
- Tránh race condition: ledger là source of truth

**File:** `schema/02_tables.sql` - Table `inventory_ledger`

### 3. ✅ Cải thiện CHECK Constraints cho stock_events

**Vấn đề:** Thiếu ràng buộc nghiệp vụ theo loại chứng từ.

**Giải pháp:** Thêm CHECK constraints chi tiết:
- **IMPORT**: `to_warehouse_id` required, `from_warehouse_id` NULL
- **EXPORT**: `from_warehouse_id` required, `to_warehouse_id` NULL
- **TRANSFER**: Cả hai warehouse required, phải khác nhau, không có partners
- **ADJUSTMENT**: Chỉ một warehouse (from OR to), không có partners
- **RETURN**: Ít nhất một warehouse

**File:** `schema/02_tables.sql` - Table `stock_events`

### 4. ✅ Cải thiện stock_event_items

**Vấn đề:**
- Thiếu unique constraint → có thể duplicate
- `total_price` dễ lệch với `quantity * unit_price`

**Giải pháp:**
- Thêm `line_no` và unique constraint `(stock_event_id, line_no)`
- `total_price` thành GENERATED column (PostgreSQL 12+)
- Thêm optional fields: `location_id`, `lot_number`, `serial_number` (mở rộng tương lai)

**File:** `schema/02_tables.sql` - Table `stock_event_items`

### 5. ✅ Sửa Partners Address

**Vấn đề:** `partners.address` là text field, không nhất quán với bảng `addresses`.

**Giải pháp:**
- Bỏ field `address` từ `partners`
- Thêm bảng `partner_addresses` (junction table)
- Hỗ trợ multiple addresses per partner
- Field `is_default` để đánh dấu địa chỉ chính

**File:** `schema/02_tables.sql` - Tables `partners`, `partner_addresses`

### 6. ✅ Tối ưu Indexes

**Thêm indexes:**
- Composite indexes cho query patterns: `(event_type, created_at)`, `(from_warehouse_id, created_at)`
- Indexes cho reservations: `(warehouse_id, product_id, status)` với partial index cho ACTIVE
- Indexes cho ledger: `(warehouse_id, product_id, posted_at)`
- Indexes cho partner_addresses

**File:** `schema/03_indexes.sql`

### 7. ✅ Thêm Enum reservation_status

**File:** `schema/01_enums.sql`

## Kiến trúc Ledger-First (Recommended)

Schema hiện tại hỗ trợ cả hai approach:

1. **Ledger-First (Khuyến nghị):**
   - Tất cả movements ghi vào `inventory_ledger` (immutable)
   - `stock_balance` là materialized view hoặc cached table
   - Có thể rebuild `stock_balance` từ ledger khi cần
   - Audit dễ dàng, rollback dễ dàng

2. **Balance-First (Hiện tại cũng hỗ trợ):**
   - Update trực tiếp `stock_balance`
   - Ledger là backup/audit
   - Hiệu năng tốt nhưng dễ sai lệch nếu không lock đúng

**Khuyến nghị:** Sử dụng ledger-first với transaction + SELECT FOR UPDATE khi cần.

## Các vấn đề chưa xử lý (tùy chọn)

### 1. Addresses - Province/District/Ward

Hiện tại `province_id`, `district_id`, `ward_id` là integer không có FK. 

**Nếu cần:** Tạo bảng `provinces`, `districts`, `wards` và đặt FK.

**Hiện tại:** Giữ nguyên, coi như external IDs.

### 2. Location/Bin Tracking

Đã thêm `location_id` vào `stock_event_items` (optional). 

**Nếu cần đầy đủ:** Tạo bảng `warehouse_locations` và nâng cấp `stock_balance` thành `(warehouse_id, location_id, product_id)`.

### 3. Lot/Serial Tracking

Đã thêm `lot_number`, `serial_number` vào `stock_event_items` (optional).

**Nếu cần đầy đủ:** Tạo bảng `inventory_units` hoặc `stock_lots` để track chi tiết.

### 4. Currency, Tax, Discount

Chưa có support. Nếu cần ERP integration, thêm:
- Bảng `documents` hoặc `invoices`
- Fields: `currency`, `tax_rate`, `discount_rate`

## Migration Notes

Khi migrate từ schema cũ:

1. **Partners.address → partner_addresses:**
   - Tạo records trong `partner_addresses` từ data cũ
   - Set `is_default = true` cho address đầu tiên

2. **stock_event_items:**
   - Thêm `line_no` (số thứ tự 1, 2, 3...)
   - `total_price` sẽ tự động tính (generated column)
   - Migrate data cũ với `line_no` = row number

3. **Reservations:**
   - Nếu có data reserved cũ, tạo reservations từ đó
   - Update `reserved_qty` trong `stock_balance`

4. **Inventory Ledger:**
   - Build từ `stock_events` và `stock_event_items` hiện có
   - Tính `qty_in`/`qty_out` dựa trên `event_type`

## Best Practices khi sử dụng

1. **Stock Events:**
   - Chỉ POST vào `stock_balance` và `inventory_ledger` khi status = CONFIRMED/COMPLETED
   - Sử dụng transaction + SELECT FOR UPDATE khi update `stock_balance`

2. **Reservations:**
   - Tạo reservation → UPDATE `stock_balance.reserved_qty += quantity`
   - Fulfill reservation → UPDATE `stock_balance.reserved_qty -= quantity`, `stock_balance.current_qty -= quantity`

3. **Ledger:**
   - Always write to ledger FIRST
   - Then update balance (in same transaction)
   - Ledger records are immutable (no UPDATE, only INSERT)

4. **Soft Delete:**
   - Master data (products, partners, warehouses): dùng `deleted_at`
   - Transactions (stock_events): KHÔNG delete, chỉ dùng status CANCELLED

## Files đã cập nhật

- `schema/01_enums.sql` - Thêm `reservation_status`
- `schema/02_tables.sql` - Tất cả improvements
- `schema/03_indexes.sql` - Indexes mới
- `schema/04_triggers.sql` - Trigger cho partners
- `schema/99_drop_all.sql` - Update drop order
- `schema/database.dbml` - Cập nhật diagram

## References

Review chi tiết từ expert WMS đã được implement đầy đủ với focus vào:
- Tránh sai lệch tồn kho (ledger, constraints)
- Truy vết đầy đủ (ledger, reservations)
- Hiệu năng (indexes, cached balance)
- Ràng buộc nghiệp vụ (CHECK constraints)
