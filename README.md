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

## Tech Stack

Java · Maven · Spring Boot · Spring Security · JWT · Spring Data JPA · H2/MySQL · Swagger/OpenAPI · Git

---

*Learning by building, one project at a time.*