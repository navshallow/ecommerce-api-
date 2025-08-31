# Mini E-commerce API

Simple Spring Boot mini e-commerce API with JWT auth, product catalog, cart, checkout with stock validation, and idempotent orders.

## Stack
- Java 17, Spring Boot 3
- PostgreSQL + JPA/Hibernate
- Spring Security + JWT
- Docker + docker-compose
- JUnit 5 + Testcontainers
- Swagger UI at `/swagger-ui.html`

Swagger docs live at http://localhost:8080/swagger-ui.html once the app is up.

## Running locally
```bash
# Build and run with Docker
docker-compose up --build

# API available at http://localhost:8080
```

Environment vars (docker-compose already sets defaults):
```
DB_URL=jdbc:postgresql://db:5432/ecommerce
DB_USER=postgres
DB_PASSWORD=postgres
JWT_SECRET=bXktc3VwZXItbG9uZy1qd3Qtc2VjcmV0LXRleHQtYmFzZTY0
JWT_EXPIRATION=86400000
```

## API quick start
1. Register: `POST /api/auth/register` `{ "username": "alice", "password": "password123" }`
2. Login: `POST /api/auth/login` → grab `token`
3. Auth header: `Authorization: Bearer <token>`
4. Create product, add to cart, checkout.

## Endpoints
| Method | Path | Description |
| --- | --- | --- |
| POST | /api/auth/register | Register user |
| POST | /api/auth/login | Login and get JWT |
| GET | /api/products | List products (public) |
| GET | /api/products/{id} | Get product by id (public) |
| POST | /api/products | Create product (auth) |
| PUT | /api/products/{id} | Update product (auth) |
| DELETE | /api/products/{id} | Delete product (auth) |
| GET | /api/cart | View cart (auth) |
| POST | /api/cart/add | Add item to cart (auth) |
| POST | /api/cart/remove | Remove item from cart (auth) |
| POST | /api/orders/checkout | Create order with idempotency key (auth) |
| GET | /api/orders | List orders for user (auth) |

Checkout rules: uses `@Transactional` with pessimistic locks, validates stock and rolls back on errors. Idempotent per `idempotencyKey` on `orders` table.

## Tests
```bash
mvn test
```
Tests use Testcontainers with PostgreSQL.
