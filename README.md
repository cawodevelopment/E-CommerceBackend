# E-Commerce Backend Microservices

A small e-commerce backend built as a set of independently deployable services. The project was completed to practice developing microservices and applying basic system design concepts, including service boundaries, API gateway routing, asymmetric JWT authentication, and data ownership.

## System design

Nginx is the public entry point on port `8080` and routes requests to the user, catalog, inventory, and order services. The order service calls catalog, inventory, and payment services during checkout. Services use signed JWTs; the user service signs tokens with an RSA private key and the other services verify them with the matching public key.

![System Design](assets/system_design.png)

## User-facing API

Use `http://localhost:8080` as the base URL. Protected routes require `Authorization: Bearer <token>`. Roles are `USER` and `ADMIN`.

| Method | Resource | Endpoint | Authorised role |
|---|---|---|---|
| POST | Register account | `/api/auth/register` | Public |
| POST | Log in | `/api/auth/login` | Public |
| GET | Current user | `/api/users/me` | Any authenticated user |
| DELETE | Delete current user | `/api/users/me` | Any authenticated user |
| GET | List products (paginated) | `/api/products` | USER, ADMIN |
| GET | Product details | `/api/products/{id}` | USER, ADMIN |
| POST | Create product | `/api/products` | ADMIN |
| PUT | Update product | `/api/products/{id}` | ADMIN |
| DELETE | Soft-delete product | `/api/products/{id}` | ADMIN |
| GET | Stock for product | `/api/inventory/{product_id}` | USER, ADMIN |
| PUT | Set product stock | `/api/inventory/{product_id}` | ADMIN |
| GET | View current cart | `/api/cart` | USER |
| POST | Add item to cart | `/api/cart/items` | USER |
| POST | Remove item from cart | `/api/cart/items/{product_id}` | USER |
| GET | List current user's orders | `/api/orders` | USER |
| GET | Get order details | `/api/orders/{id}` | USER (owner) |
| POST | Checkout current cart | `/api/orders/checkout` | USER |

The payment endpoint and inventory reservation endpoints are internal service APIs and are not routed through Nginx as user-facing endpoints.

## Database design

Each service owns a separate PostgreSQL database: `user_service`, `catalog_service`, `inventory_service`, `order_service`, and `payment_service`. The schema and relationships are shown below.

![Database Design](assets/database_design.png)

## Tech stack and requirements

- Java 27
- Spring Boot 4.2.0, Spring MVC, Spring Security, Spring Data JPA, and Bean Validation
- PostgreSQL 16
- Nginx (`stable-alpine`) as the API gateway/reverse proxy
- Docker and Docker Compose for the full stack
- Maven Wrapper included in each service; dependencies are declared in each service's `pom.xml` and downloaded by Maven on first build
- JJWT 0.13.0 for JWT handling; PostgreSQL JDBC driver and Lombok are also used

## Project structure

```text
.
├── user-service/       # Registration, login, users, and JWT issuing
├── catalog-service/    # Product catalogue
├── inventory-service/  # Stock and internal reservations
├── order-service/      # Carts, orders, and checkout orchestration
├── payment-service/    # Internal payment processing (mock gateway)
├── postgres/init       # SQL that creates one database per service
├── bruno/              # Bruno API request collection
├── compose.yaml        # Local multi-service stack
├── nginx.conf          # Public route forwarding
├── system_design.png
└── database_design.png
```

Each service follows a standard Spring Boot layout with Java sources under `src/main/java`, configuration in `src/main/resources`, and tests under `src/test/java`.

## Setup

1. Install Docker with the Compose plugin and Java 27 if you also want to build or run a service outside Docker.
2. Create RSA keys in a `keys` directory. These keys are mounted into the user service (private and public) and the other services (public):

   ```bash
   mkdir -p keys
   openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out keys/private.pem
   openssl pkey -in keys/private.pem -pubout -out keys/public.pem
   ```

3. Create a root `.env` file for Compose:

   ```dotenv
   POSTGRES_USER=app
   POSTGRES_PASSWORD=change-this-local-password
   ADMIN_PASSWORD=change-this-admin-password
   ```

   `ADMIN_PASSWORD` seeds the initial `admin@example.com` administrator account when the user service starts. Keep the private key and `.env` file out of version control and use suitable secrets in deployed environments.

4. Start the stack from the repository root:

   ```bash
   docker compose up --build
   ```

   The gateway will be available at `http://localhost:8080`. Compose initializes the five databases when the PostgreSQL data volume is first created. To stop the stack, run `docker compose down`; add `-v` only if you intend to remove the database volume and its data.

## Use

Register a standard user, then log in to receive a JWT. The login response is the token string. Example using curl:

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"email":"buyer@example.com","password":"secret123"}'

curl -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"buyer@example.com","password":"secret123"}'
```

Copy the returned token into `TOKEN`, then browse the product catalogue:

```bash
TOKEN='<jwt returned by login>'
curl 'http://localhost:8080/api/products?page=0&size=10' \
  -H "Authorization: Bearer $TOKEN"
```

Add a product to the cart using its product ID and a quantity:

```bash
curl -X POST http://localhost:8080/api/cart/items \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"productId":1,"quantity":2}'
```

The seeded administrator account can create and manage products. Use `admin@example.com` with the `ADMIN_PASSWORD` value from `.env` to log in; then call `POST /api/products` with a JSON body such as `{"name":"Example item","description":"Demo product","priceCents":1299,"currency":"GBP"}`.

The `bruno/E-Commerce Backend` directory contains request examples for the API.
