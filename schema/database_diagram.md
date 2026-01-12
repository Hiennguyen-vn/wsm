# Database ERD Diagram

## Mermaid ERD Diagram

```mermaid
erDiagram
    users ||--o{ user_roles : "has"
    roles ||--o{ user_roles : "assigned to"
    users ||--o{ warehouses : "manages"
    users ||--o{ stock_events_created : "creates"
    users ||--o{ stock_events_confirmed : "confirms"
    addresses ||--o| warehouses : "has"
    warehouses ||--o{ stock_balance : "has stock"
    warehouses ||--o{ stock_events_from : "from"
    warehouses ||--o{ stock_events_to : "to"
    products ||--o{ stock_balance : "in warehouse"
    products ||--o{ stock_event_items : "includes"
    categories ||--o{ products : "contains"
    categories ||--o{ categories : "parent"
    partners ||--o{ stock_events_from_partner : "imports from"
    partners ||--o{ stock_events_to_partner : "exports to"
    stock_events ||--o{ stock_event_items : "has items"

    users {
        bigserial unique_id PK
        varchar name
        varchar username UK
        varchar password_hash
        entity_status status
        timestamptz created_at
        timestamptz updated_at
        timestamptz deleted_at
    }

    roles {
        bigserial id PK
        varchar code UK
        varchar name
        timestamptz created_at
        timestamptz updated_at
    }

    user_roles {
        bigint user_id PK,FK
        bigint role_id PK,FK
        timestamptz created_at
    }

    addresses {
        bigserial address_id PK
        integer province_id
        integer district_id
        integer ward_id
        varchar detail
        timestamptz created_at
        timestamptz updated_at
    }

    warehouses {
        bigserial id PK
        varchar code UK
        varchar name
        bigint address_id FK
        warehouse_type type
        entity_status status
        bigint manager_id FK
        decimal capacity_area
        timestamptz created_at
        timestamptz updated_at
        timestamptz deleted_at
    }

    partners {
        bigserial id PK
        partner_type type
        varchar code UK
        varchar name
        varchar contact_name
        varchar phone
        varchar email
        varchar address
        varchar tax_code
        entity_status status
        varchar bank_id
        varchar bank_account
        timestamptz created_at
        timestamptz updated_at
        timestamptz deleted_at
    }

    categories {
        bigserial id PK
        varchar code UK
        varchar name
        text description
        entity_status status
        bigint parent_id FK
        timestamptz created_at
        timestamptz updated_at
        timestamptz deleted_at
    }

    products {
        bigserial id PK
        varchar sku UK
        varchar code UK
        varchar name
        varchar unit
        bigint category_id FK
        decimal cost_price
        decimal selling_price
        entity_status status
        text description
        varchar image_url
        timestamptz created_at
        timestamptz updated_at
        timestamptz deleted_at
    }

    stock_balance {
        bigserial id PK
        bigint warehouse_id FK
        bigint product_id FK
        decimal current_qty
        decimal reserved_qty
        timestamptz updated_at
    }

    stock_events {
        bigserial id PK
        varchar reference_code UK
        stock_event_type event_type
        bigint from_warehouse_id FK
        bigint to_warehouse_id FK
        bigint from_partner_id FK
        bigint to_partner_id FK
        stock_event_status status
        bigint created_by FK
        bigint confirmed_by FK
        timestamptz confirmed_at
        text description
        timestamptz created_at
        timestamptz updated_at
    }

    stock_event_items {
        bigserial id PK
        bigint stock_event_id FK
        bigint product_id FK
        decimal quantity
        decimal unit_price
        decimal total_price
        timestamptz created_at
    }
```

## Entity Types

### Enum Types
- **stock_event_type**: IMPORT, EXPORT, TRANSFER, ADJUSTMENT, RETURN
- **entity_status**: ACTIVE, INACTIVE, SUSPENDED, DELETED
- **stock_event_status**: PENDING, CONFIRMED, CANCELLED, COMPLETED
- **warehouse_type**: MAIN, DISTRIBUTION, RETAIL, TEMPORARY
- **partner_type**: SUPPLIER, CUSTOMER, BOTH

### Key Abbreviations
- **PK**: Primary Key
- **FK**: Foreign Key
- **UK**: Unique Key
