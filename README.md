# EIC-Projects

A collection of Java practice mini-projects focused on building a strong foundation in Java development and backend engineering.

## Projects

### 1. Banking System — Core Java
A menu-driven console application simulating basic banking operations.

- Account creation and login
- Deposits, withdrawals, and balance enquiry
- Transaction history
- OOP, collections, input validation, and exception handling

### 2. Employee Management REST API — Spring Boot
A RESTful API for managing employee records using Spring technologies.

- Employee CRUD operations
- Spring Boot, Spring Web, and Spring Data JPA
- Database integration with H2 or MySQL
- DTOs, validation, and global exception handling
- Pagination, sorting, and Swagger/OpenAPI documentation

### 3. Product Catalog + Authentication API — Spring Boot & JWT
A secured REST API combining user authentication with a searchable product catalog.

- User registration and login with BCrypt-encoded passwords
- Stateless JWT authentication (24-hour token expiry) using Spring Security
- Public endpoints (`/auth/**`) and JWT-protected endpoints (`/products/**`, `/categories/**`)
- Category and Product CRUD with a one-to-many relationship
- Search by name, filtering by category and price range
- Pagination and sorting
- DTOs, validation, and global exception handling with a consistent JSON error format
- Swagger/OpenAPI documentation

### 4. Order Management Service — Spring Boot
A single-service order backend with a transactional domain and a status workflow.

- Create orders with multiple items; totals calculated server-side
- Order lifecycle: `CREATED → PAID → SHIPPED → DELIVERED`, with no skipped or backward transitions
- Payment simulation and order cancellation (while `CREATED`)
- Get order by ID and paginated list of orders
- DTOs, validation, and global exception handling with a consistent JSON error format
- Swagger/OpenAPI documentation

### 5. Microservice Design Patterns — Spring Boot & Spring Cloud Config
Projects 3 and 4 split into independent services, each with its own database and no shared code.

| Service | Port | Database | Responsibility |
|---|---|---|---|
| `config-server` | 8888 | none | Serves configuration to the other services |
| `auth-service` | 8081 | `auth_db` | Users, registration, login, JWT issuing |
| `catalogue-service` | 8082 | `catalogue_db` | Categories and products |
| `order-service` | 8083 | `order_db` | Orders, payment simulation, cancellation |

- JWT issued by `auth-service` and verified independently by the other two services
- Role-based access (`ADMIN` includes `USER`); users can access only their own orders
- URL versioning: all endpoints are under `/api/v1`
- Centralised configuration with Spring Cloud Config Server (native backend)

**Running it**

1. Create the MySQL databases `auth_db`, `catalogue_db` and `order_db`.
2. Create a `.env` file in the Project 5 folder:

   ```
   DB_USER=
   DB_PASSWORD=
   JWT_SECRET=
   JWT_ISSUER=
   JWT_EXPIRATION=
   ADMIN_NAME=
   ADMIN_EMAIL=
   ADMIN_PASSWORD=
   ```

3. Start `config-server` first, then `auth-service`, `catalogue-service` and `order-service`.

Tables are recreated on every restart (`ddl-auto=create`).

**Swagger UI**

- Auth: `http://localhost:8081/swagger-ui.html`
- Catalogue: `http://localhost:8082/swagger-ui.html`
- Order: `http://localhost:8083/swagger-ui.html`

## Tech Stack

Java · Maven · Spring Boot · Spring Security · Spring Cloud Config · JWT · Spring Data JPA · H2/MySQL · Swagger/OpenAPI · Git

---

*Learning by building, one project at a time.*