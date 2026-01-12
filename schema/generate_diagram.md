# Hướng dẫn tạo Database Diagram

Có nhiều cách để tạo hình ảnh database từ schema:

## 1. Sử dụng dbdiagram.io (Khuyên dùng)

1. Truy cập https://dbdiagram.io
2. Click "Import DBML" hoặc paste nội dung file `database.dbml`
3. Diagram sẽ được render tự động
4. Có thể export thành:
   - PNG
   - PDF
   - Postgres SQL
   - MySQL
   - MongoDB

**File DBML**: `schema/database.dbml`

## 2. Sử dụng Mermaid (Render trong Markdown)

File `database_diagram.md` đã có sẵn Mermaid diagram. Các editor hỗ trợ:
- GitHub (tự động render)
- GitLab (tự động render)
- VS Code với extension "Markdown Preview Mermaid Support"
- Các Markdown viewers hỗ trợ Mermaid

**File Mermaid**: `schema/database_diagram.md`

## 3. Sử dụng pgAdmin (Nếu đã có database)

1. Kết nối database PostgreSQL
2. Right-click vào database
3. Chọn "Generate ERD"
4. pgAdmin sẽ tự động tạo diagram từ schema thực tế

## 4. Sử dụng DBeaver

1. Kết nối database
2. Right-click database → View Diagram
3. DBeaver sẽ tạo ERD từ schema

## 5. Sử dụng online tools khác

- **dbdesigner.net**: Import SQL schema
- **draw.io**: Tạo thủ công hoặc import từ SQL
- **Lucidchart**: Tạo thủ công
- **MySQL Workbench**: Import SQL (mặc dù là PostgreSQL)

## Khuyến nghị

**dbdiagram.io** là lựa chọn tốt nhất vì:
- ✅ Hỗ trợ DBML format (đã có sẵn file)
- ✅ Render đẹp, professional
- ✅ Export nhiều format
- ✅ Miễn phí
- ✅ Không cần cài đặt

## Quick Start với dbdiagram.io

1. Mở file `schema/database.dbml`
2. Copy toàn bộ nội dung
3. Vào https://dbdiagram.io
4. Click "Import" → Paste DBML
5. Diagram sẽ hiện ra ngay!
