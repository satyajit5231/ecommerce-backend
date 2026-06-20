# E-Commerce Backend API

A production-ready RESTful backend API for an e-commerce platform built with Java Spring Boot.

## Tech Stack
- Java 21, Spring Boot 3.x
- Spring Security + JWT (RBAC - Admin/Customer)
- PostgreSQL with JPA/Hibernate
- Maven, Docker, GitHub Actions CI/CD
- Swagger/OpenAPI 3.0

## Features
- JWT stateless authentication + RBAC (Admin, Customer)
- 25+ REST API endpoints — products, cart, orders, users
- Server-side pagination and sorting for products
- Global exception handling with @RestControllerAdvice
- 85%+ unit test coverage with JUnit 5 + Mockito
- Swagger UI available at `/swagger-ui.html`

## API Endpoints

### Auth
- `POST /api/auth/register` — Register user
- `POST /api/auth/login` — Login and get JWT

### Products
- `GET /api/products` — List products (paginated, filterable)
- `GET /api/products/{id}` — Get product by ID
- `POST /api/products` — Create product (Admin)
- `PUT /api/products/{id}` — Update product (Admin)
- `DELETE /api/products/{id}` — Delete product (Admin)

### Cart
- `GET /api/cart` — Get cart
- `POST /api/cart/add?productId=1&quantity=2` — Add to cart
- `DELETE /api/cart/remove?productId=1` — Remove from cart

### Orders
- `POST /api/orders/checkout` — Checkout cart
- `GET /api/orders` — Get my orders
- `GET /api/orders/{id}` — Get order by ID

## Running Locally
```bash
# Create database
createdb ecommerce_db

# Update application.yml with your PostgreSQL password
mvn spring-boot:run
```
