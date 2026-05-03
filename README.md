# E-Commerce Microservices Architecture

> **Spring Boot 3.2 + Spring Cloud Gateway + Eureka + OpenFeign**

A complete, industry-standard microservices system for e-commerce with Product, User, and Order services,
API Gateway for centralized routing, and Eureka for service discovery.

---

## Architecture Overview

```
┌──────────────┐
│  Client App  │ (Browser / Postman / Mobile)
└──────┬───────┘
       │ REST (JSON)
       ▼
┌──────────────────────────────────────┐    ┌─────────────────┐
│        API Gateway  :8080            │◄──►│  Eureka Server  │
│  (Spring Cloud Gateway)              │    │     :8761       │
│  • Route: /api/products/** → :8081   │    │  (Discovery)    │
│  • Route: /api/users/**    → :8082   │    └─────────────────┘
│  • Route: /api/orders/**   → :8083   │           ▲
│  • Route: /api/cart/**     → :8083   │           │ Register
└──────┬───────┬──────┬────────────────┘           │
       │       │      │                            │
       ▼       ▼      ▼                            │
┌──────────┐ ┌──────────┐ ┌─────────────────┐     │
│ Product  │ │  User    │ │  Order Service  │─────┘
│ Service  │ │  Service │ │     :8083       │
│  :8081   │ │  :8082   │ │                 │
│          │ │          │ │ • Cart Mgmt     │
│ • CRUD   │ │ • Register│ │ • Place Order   │
│ • Stock  │ │ • Login  │ │ • View Orders   │
│ • Search │ │ • Profile│ │ • Order Status  │
└────┬─────┘ └────┬─────┘ └──┬──────┬───────┘
     │            │           │      │
     │            │      Feign│ Feign│
     │            │    ◄──────┘      │
     │            │◄─────────────────┘
     ▼            ▼
  [ProductDB]  [UserDB]           [OrderDB]
   (H2 mem)    (H2 mem)          (H2 mem)
```

### Key Design Patterns
- **API Gateway Pattern** — Single entry point for all client requests
- **Service Discovery** — Eureka-based automatic service registration
- **Database per Service** — Each service has its own isolated database
- **Synchronous Communication** — OpenFeign for inter-service REST calls
- **DTO Pattern** — Clean separation of internal entities from API contracts
- **Fallback Pattern** — Graceful degradation when services are unavailable

---

## Services & Ports

| Service           | Port | Purpose                          |
|-------------------|------|----------------------------------|
| Discovery Server  | 8761 | Eureka service registry          |
| API Gateway       | 8080 | Centralized routing & CORS       |
| Product Service   | 8081 | Product catalog & inventory      |
| User Service      | 8082 | User registration & profiles     |
| Order Service     | 8083 | Cart, orders, inter-service comm |

---

## Prerequisites

- **Java 17+** (`java -version`)
- **Maven 3.8+** (`mvn -version`)

---

## Startup Order (Important!)

Start services in this exact order:

```bash
# Terminal 1 — Discovery Server (start first, wait for it to be ready)
cd discovery-server
mvn spring-boot:run

# Terminal 2 — Product Service
cd product-service
mvn spring-boot:run

# Terminal 3 — User Service
cd user-service
mvn spring-boot:run

# Terminal 4 — Order Service
cd order-service
mvn spring-boot:run

# Terminal 5 — API Gateway (start last)
cd api-gateway
mvn spring-boot:run
```

Wait ~30 seconds after all services start for Eureka registration to complete.

Verify at: **http://localhost:8761** (Eureka Dashboard)

---

## Complete API Reference

All requests go through the **API Gateway at `http://localhost:8080`**.

### Product Service APIs

```bash
# Create a product
POST http://localhost:8080/api/products
Content-Type: application/json

{
  "name": "iPhone 15 Pro",
  "description": "Latest Apple smartphone with A17 Pro chip",
  "price": 1199.99,
  "category": "Electronics",
  "stockQuantity": 100,
  "imageUrl": "https://example.com/iphone.jpg"
}

# Get all products
GET http://localhost:8080/api/products

# Get product by ID
GET http://localhost:8080/api/products/1

# Get products by category
GET http://localhost:8080/api/products/category/Electronics

# Search products
GET http://localhost:8080/api/products/search?keyword=MacBook

# Update product
PUT http://localhost:8080/api/products/1
{
  "price": 2299.99,
  "stockQuantity": 75
}

# Delete product
DELETE http://localhost:8080/api/products/1

# Check stock
GET http://localhost:8080/api/products/1/stock
```

### User Service APIs

```bash
# Register a user
POST http://localhost:8080/api/users/register
Content-Type: application/json

{
  "firstName": "Alice",
  "lastName": "Johnson",
  "email": "alice@example.com",
  "password": "securePass123",
  "phone": "+1-555-0199",
  "addressLine": "789 Pine Street",
  "city": "Chicago",
  "state": "IL",
  "zipCode": "60601",
  "country": "USA"
}

# Login
POST http://localhost:8080/api/users/login
{
  "email": "john@example.com",
  "password": "password123"
}

# Get all users
GET http://localhost:8080/api/users

# Get user by ID
GET http://localhost:8080/api/users/1

# Update user
PUT http://localhost:8080/api/users/1
{
  "phone": "+1-555-9999",
  "city": "Boston"
}

# Delete user
DELETE http://localhost:8080/api/users/1
```

### Cart APIs

```bash
# Add item to cart (fetches product info via Feign → Product Service)
POST http://localhost:8080/api/cart/add
Content-Type: application/json

{
  "userId": 1,
  "productId": 1,
  "quantity": 2
}

# Add another item
POST http://localhost:8080/api/cart/add
{
  "userId": 1,
  "productId": 3,
  "quantity": 1
}

# View cart
GET http://localhost:8080/api/cart/1

# Update cart item quantity
PUT http://localhost:8080/api/cart/1/items/1?quantity=3

# Remove item from cart
DELETE http://localhost:8080/api/cart/1/items/1

# Clear entire cart
DELETE http://localhost:8080/api/cart/1/clear
```

### Order APIs

```bash
# Place order (converts cart → order, reduces stock via Feign → Product Service,
#              fetches shipping from Feign → User Service)
POST http://localhost:8080/api/orders/place
Content-Type: application/json

{
  "userId": 1,
  "paymentMethod": "CREDIT_CARD"
}

# Place order with custom shipping address
POST http://localhost:8080/api/orders/place
{
  "userId": 1,
  "paymentMethod": "UPI",
  "shippingAddress": "999 Express Lane",
  "shippingCity": "Miami",
  "shippingState": "FL",
  "shippingZipCode": "33101",
  "shippingCountry": "USA"
}

# View order by ID (full details with items & shipping)
GET http://localhost:8080/api/orders/1

# View order by order number
GET http://localhost:8080/api/orders/number/ORD-A1B2C3D4

# View all orders for a user
GET http://localhost:8080/api/orders/user/1

# View all orders (admin)
GET http://localhost:8080/api/orders

# Update order status
PUT http://localhost:8080/api/orders/1/status?status=SHIPPED
```

---

## Complete End-to-End Flow

```
Step 1: Register User    → POST /api/users/register
Step 2: Browse Products   → GET  /api/products
Step 3: Add to Cart       → POST /api/cart/add        (Feign → Product Service for validation)
Step 4: View Cart         → GET  /api/cart/{userId}
Step 5: Place Order       → POST /api/orders/place     (Feign → User + Product Service)
Step 6: View Order        → GET  /api/orders/{id}
Step 7: Track Status      → GET  /api/orders/user/{userId}
```

---

## Project Structure

```
microservices/
├── discovery-server/          # Eureka Server (:8761)
├── api-gateway/               # Spring Cloud Gateway (:8080)
│   └── filter/LoggingFilter   # Request/response logging
├── product-service/           # Product CRUD + Stock (:8081)
│   ├── entity/Product
│   ├── dto/ProductDTO
│   ├── repository/ProductRepository
│   ├── service/ProductService
│   └── controller/ProductController
├── user-service/              # User Auth + Profile (:8082)
│   ├── entity/User
│   ├── dto/UserDTO
│   ├── repository/UserRepository
│   ├── service/UserService
│   └── controller/UserController
└── order-service/             # Cart + Order + Feign (:8083)
    ├── entity/{Cart, CartItem, Order, OrderItem}
    ├── dto/OrderDTO
    ├── client/{ProductClient, UserClient}  ← OpenFeign
    ├── service/{CartService, OrderService}
    └── controller/{CartController, OrderController}
```

---

## Seed Data

Pre-loaded when services start:

**Products:** MacBook Pro 16", Sony WH-1000XM5, Nike Air Max 270, Programming Book, Green Tea
**Users:** John Doe (john@example.com), Jane Smith (jane@example.com), Admin (admin@example.com)

All passwords: `password123` (admin: `admin123`)

---

## H2 Console Access

Each service has an H2 console for debugging:

- Product DB: http://localhost:8081/h2-console (JDBC URL: `jdbc:h2:mem:productdb`)
- User DB: http://localhost:8082/h2-console (JDBC URL: `jdbc:h2:mem:userdb`)
- Order DB: http://localhost:8083/h2-console (JDBC URL: `jdbc:h2:mem:orderdb`)
