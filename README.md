# ShopBrite UK

A RESTful e-commerce backend API built with Spring Boot. Supports product browsing, cart management, order placement, and admin controls with JWT-based authentication.

## Tech Stack

| Layer        | Technology                          |
|--------------|-------------------------------------|
| Framework    | Spring Boot 3.5 (Java 17)           |
| Security     | Spring Security + JWT (JJWT 0.11.5) |
| Database     | MySQL + Spring Data JPA / Hibernate |
| Validation   | Jakarta Bean Validation             |
| API Docs     | Springdoc OpenAPI / Swagger UI      |
| Build Tool   | Maven                               |

## Installation

```bash
git clone https://github.com/hemanthreddycodes/shopbrite-uk.git
cd shopbrite-uk
```

Create a MySQL database:

```sql
CREATE DATABASE shopbrite_uk;
```

Set the required environment variables (see [Environment Variables](#environment-variables)), then build:

```bash
./mvnw clean install
```

## Run Locally

```bash
./mvnw spring-boot:run
```

The server starts at `http://localhost:8080`.
Swagger UI is available at `http://localhost:8080/swagger-ui.html`.

## API Endpoints

### Auth — `/api/auth`

| Method | Endpoint        | Description          | Auth Required |
|--------|-----------------|----------------------|---------------|
| POST   | `/register`     | Register a new user  | No            |
| POST   | `/login`        | Login, returns JWT   | No            |

### Products — `/api/products`

| Method | Endpoint          | Description                              | Auth Required |
|--------|-------------------|------------------------------------------|---------------|
| GET    | `/`               | List products (paginated, filter by category) | No       |
| GET    | `/{id}`           | Get product summary                      | No            |
| GET    | `/{id}/detail`    | Get full product detail                  | No            |

### Cart — `/api/cart`

| Method | Endpoint              | Description              | Auth Required |
|--------|-----------------------|--------------------------|---------------|
| GET    | `/`                   | View current cart        | Yes (USER)    |
| POST   | `/items`              | Add item to cart         | Yes (USER)    |
| PUT    | `/items/{cartItemId}` | Update item quantity     | Yes (USER)    |
| DELETE | `/items/{cartItemId}` | Remove item from cart    | Yes (USER)    |

### Orders — `/api/orders`

| Method | Endpoint       | Description              | Auth Required |
|--------|----------------|--------------------------|---------------|
| POST   | `/`            | Place order from cart    | Yes (USER)    |
| GET    | `/`            | List user's orders       | Yes (USER)    |
| GET    | `/{orderId}`   | Get order detail         | Yes (USER)    |

### Admin — Products `/api/admin/products`

| Method | Endpoint | Description          | Auth Required |
|--------|----------|----------------------|---------------|
| POST   | `/`      | Create product       | Yes (ADMIN)   |
| PUT    | `/{id}`  | Update product       | Yes (ADMIN)   |
| DELETE | `/{id}`  | Delete product       | Yes (ADMIN)   |

### Admin — Orders `/api/admin/orders`

| Method | Endpoint               | Description                        | Auth Required |
|--------|------------------------|------------------------------------|---------------|
| GET    | `/`                    | List all orders (filter by status) | Yes (ADMIN)   |
| PATCH  | `/{orderId}/status`    | Update order status                | Yes (ADMIN)   |

## Authentication

The API uses **JWT Bearer token** authentication.

1. Register or login via `/api/auth/register` or `/api/auth/login`
2. Copy the `token` from the response
3. Include it in subsequent requests:

```
Authorization: Bearer <your-token>
```

Tokens expire after **24 hours** (`86400000` ms). Role-based access control enforces `USER` and `ADMIN` permissions.

## Environment Variables

| Variable      | Description                      | Example                                          |
|---------------|----------------------------------|--------------------------------------------------|
| `DB_URL`      | JDBC connection URL for MySQL    | `jdbc:mysql://localhost:3306/shopbrite_uk`        |
| `DB_USERNAME` | MySQL username                   | `root`                                           |
| `DB_PASSWORD` | MySQL password                   | `your_password`                                  |

Set these before running the app:

```bash
export DB_URL=jdbc:mysql://localhost:3306/shopbrite_uk
export DB_USERNAME=root
export DB_PASSWORD=your_password
```
