# WSM Docker Deployment

Docker Compose configuration for the Warehouse Management System.

## Services

| Service | Port | Description |
|---------|------|-------------|
| postgres | 5432 | PostgreSQL database |
| redis | 6379 | Redis cache |
| keycloak | 8080 | Identity provider |
| backend | 8081 | Spring Boot API |
| frontend | 3000 | React application |

## Quick Start

### Start all services
```bash
docker-compose up -d
```

### Start only infrastructure
```bash
docker-compose up -d postgres redis keycloak
```

### View logs
```bash
docker-compose logs -f backend
```

### Stop all services
```bash
docker-compose down
```

### Reset database
```bash
docker-compose down -v
docker-compose up -d
```

## Default Credentials

### Keycloak Admin Console
- URL: http://localhost:8080
- Username: admin
- Password: admin

### Application Users (in WSM realm)
| Username | Password | Role |
|----------|----------|------|
| admin | admin123 | ADMIN |
| keeper | keeper123 | WAREHOUSE_KEEPER |
| accountant | accountant123 | INVENTORY_ACCOUNTANT |

## Configuration

Copy `.env.example` to `.env` and modify as needed:
```bash
cp .env.example .env
```
