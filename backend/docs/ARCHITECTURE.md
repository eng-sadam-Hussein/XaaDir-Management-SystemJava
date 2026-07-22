# Backend Architecture

```text
React client
    ↓ Axios / JSON / JWT
REST Controllers
    ↓ validated DTOs
Service Layer
    ↓ business workflow + authorization + audit context
Spring Data Repositories / JdbcTemplate
    ↓
PostgreSQL xaadir_db
    ├── constraints
    ├── triggers
    ├── operational functions
    ├── reporting views
    └── audit logs
```

## Packages

- `config`: Spring Security, OpenAPI, startup database verification, role initialization
- `controller`: versioned REST endpoints
- `domain.entity`: exact mappings for all 14 database tables
- `domain.enums`: database-safe enum values
- `dto`: request and response contracts
- `exception`: centralized API errors
- `repository`: JPA repositories and native database-function calls
- `security`: JWT authentication and current-user access
- `service`: transactional business logic and DTO mapping
- `web`: standard response and pagination wrappers

## Integrity strategy

Business validation exists in both layers:

1. The service layer gives clear errors and controls permissions.
2. PostgreSQL constraints and triggers protect data even when modified outside the API.
3. Critical attendance transitions call the accepted PostgreSQL functions.
4. Hibernate validates entity-to-table compatibility at startup.
5. Flyway can create the same schema in a new empty database.
