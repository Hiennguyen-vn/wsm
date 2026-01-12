# WSM Backend - Warehouse Management System

Spring Boot REST API backend for the Warehouse Management System.

## Tech Stack

- **Framework**: Spring Boot 3.2.2
- **Language**: Java 17
- **Database**: PostgreSQL 16
- **ORM**: Spring Data JPA (Hibernate)
- **Security**: Spring Security OAuth2 Resource Server
- **Identity Provider**: Keycloak 24
- **Cache**: Redis 7
- **API Documentation**: OpenAPI 3 (Swagger UI)
- **Migration**: Flyway

## Features (Use Cases)

| UC# | Feature | Role |
|-----|---------|------|
| UC01 | Login | All |
| UC02 | Create User Account | Admin |
| UC03 | Assign User Roles | Admin |
| UC04 | Change Password | All |
| UC05 | Add New Product | Admin, Warehouse Keeper |
| UC06 | Edit Product Information | Admin, Warehouse Keeper |
| UC07 | Delete Product | Admin, Warehouse Keeper |
| UC08 | Search Product | All |
| UC09 | Categorize Products | All |
| UC10 | Create Goods Receipt Note (Import) | Admin, Warehouse Keeper |
| UC11 | Create Goods Issue Note (Export) | Admin, Warehouse Keeper |
| UC12 | View Stock in Real Time | All |
| UC13 | Low Stock Alert | All |
| UC14 | View Product Transaction History | All |

## API Endpoints

### User Management
- `POST /api/users` - Create new user
- `PUT /api/users/{id}/roles` - Update user roles
- `PUT /api/users/password` - Change password
- `GET /api/users` - List all users
- `GET /api/users/{id}` - Get user by ID
- `DELETE /api/users/{id}` - Delete user

### Product Management
- `POST /api/products` - Create product
- `PUT /api/products/{id}` - Update product
- `DELETE /api/products/{id}` - Delete product
- `GET /api/products` - List all products
- `GET /api/products/{id}` - Get product by ID
- `GET /api/products/search?keyword=` - Search products
- `GET /api/products/category/{categoryId}` - Products by category

### Stock Operations
- `POST /api/stock-events/import` - Create import event
- `POST /api/stock-events/export` - Create export event
- `POST /api/stock-events` - Create general stock event
- `POST /api/stock-events/{id}/confirm` - Confirm event
- `POST /api/stock-events/{id}/cancel` - Cancel event
- `GET /api/stock-events` - List stock events
- `GET /api/stock-events/{id}` - Get event by ID

### Inventory
- `GET /api/inventory/stock` - View current stock
- `GET /api/inventory/alerts` - Get low stock alerts
- `GET /api/inventory/history` - View transaction history

## Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+
- Docker & Docker Compose

### Development Setup

1. Start infrastructure services:
```bash
cd docker
docker-compose up -d postgres redis keycloak
```

2. Run the application:
```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

3. Access Swagger UI:
```
http://localhost:8081/api/swagger-ui.html
```

### Docker Deployment

```bash
cd docker
docker-compose up -d
```

## Configuration

Environment variables:

| Variable | Description | Default |
|----------|-------------|---------|
| DB_HOST | PostgreSQL host | localhost |
| DB_PORT | PostgreSQL port | 5432 |
| DB_NAME | Database name | wsm |
| DB_USER | Database user | postgres |
| DB_PASSWORD | Database password | postgres |
| REDIS_HOST | Redis host | localhost |
| REDIS_PORT | Redis port | 6379 |
| KEYCLOAK_ISSUER_URI | Keycloak issuer URI | http://localhost:8080/realms/wsm |
| SERVER_PORT | Application port | 8081 |
| CORS_ORIGINS | Allowed CORS origins | http://localhost:3000 |

## Project Structure

```
src/main/java/com/wsm/
├── WsmApplication.java          # Main application
├── config/                      # Configuration classes
│   ├── SecurityConfig.java      # OAuth2 Resource Server config
│   ├── OpenApiConfig.java       # Swagger config
│   └── PasswordEncoderConfig.java
├── controller/                  # REST Controllers
│   ├── UserController.java
│   ├── ProductController.java
│   ├── StockEventController.java
│   └── InventoryController.java
├── dto/                         # Data Transfer Objects
│   ├── request/
│   └── response/
├── entity/                      # JPA Entities
│   ├── enums/
│   ├── User.java
│   ├── Product.java
│   └── ...
├── exception/                   # Exception handling
├── repository/                  # Spring Data repositories
├── security/                    # Security utilities
└── service/                     # Business logic
```

## License

Proprietary - All rights reserved
