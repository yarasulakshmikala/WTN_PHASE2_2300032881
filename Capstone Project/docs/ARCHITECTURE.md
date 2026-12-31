# Agriculture Marketplace Platform — System Architecture & Requirements

> **Project Title:** Agriculture Marketplace Platform – Direct Farmer to Buyer Online Trading System  
> **Brand / App Name:** **AgriConnect** (Direct Farm-to-Buyer Marketplace)  
> **Milestone:** 1 — Requirements, System Architecture, Database Design & API Blueprint

---

## 1. Project Overview & Goals

AgriConnect connects farmers directly with consumers, retailers, and wholesalers without unnecessary intermediaries.

- **Farmers** register their farm, submit verification details, publish agricultural produce listings with stock/harvest/grade metadata, manage inventory, fulfill seller-wise suborders, dispatch deliveries, and monitor revenue/sales analytics.
- **Buyers** browse, search, filter, sort, and compare produce across farmers and locations, compare sample mandi market prices, manage cart/wishlist/addresses, place multi-farmer orders, complete Cash on Delivery (COD) or clearly labeled simulated online payments, track shipments, and submit verified-purchase reviews.
- **Admins** verify farmers, moderate listings/reviews/reports, manage categories and sample market price data, monitor all users/orders/payments, and view platform-wide revenue and category analytics.

---

## 2. Technology Stack

| Layer | Technology |
| --- | --- |
| Frontend | React 18, Vite, JavaScript (ES2022+), HTML5, CSS3, Tailwind CSS, React Router v6, Axios, Lucide React, Recharts |
| Backend | Java 17+, Spring Boot 3.x, Spring Web, Spring Security 6, JJWT (JWT), Spring Data JPA, Hibernate, Maven, Jakarta Validation |
| Database | MySQL 8.x (InnoDB, `utf8mb4_unicode_ci`) |
| Documentation & Testing | Springdoc OpenAPI / Swagger UI, JUnit 5, Mockito, Spring MockMvc / WebMvcTest, Postman Collection |
| File Storage | Local secured upload directory (`/uploads`) served safely with strict MIME, extension, size, and path-traversal validation (abstracted behind a `FileStorageService` for easy S3/GCS swap in deployment) |
| Configuration | Environment variables via `.env.example` / `application.yml` profiles (`dev`, `prod`, `test`) |

---

## 3. High-Level System Architecture

```mermaid
flowchart LR
    subgraph Client["Frontend (React + Vite + Tailwind)"]
        UI["37 Responsive Pages & Role Dashboards"]
        AX["Axios Client + JWT Interceptor"]
        UI --> AX
    end

    subgraph Server["Backend (Spring Boot 3 REST API)"]
        SEC["Spring Security + JWT Filter + RBAC"]
        CTRL["REST Controllers (/api/v1/**)"]
        SVC["Service Layer (@Transactional)"]
        MAP["DTO Mappers"]
        REPO["Spring Data JPA Repositories"]
        EXC["Global Exception Handler"]
        FS["FileStorageService (Validated Uploads)"]
        AX --> SEC --> CTRL
        CTRL --> SVC
        SVC --> MAP
        SVC --> REPO
        SVC --> FS
        CTRL -.errors.-> EXC
    end

    subgraph Data["Persistence Layer"]
        DB[("MySQL 8.x (23 Normalized Tables)")]
        DISK["Secured Upload Storage"]
        REPO --> DB
        FS --> DISK
    end
```

---

## 4. Security & Integrity Design

1. **Authentication:** Stateless JWT (`Authorization: Bearer <token>`) signed using an HMAC-SHA256 secret from environment variable `JWT_SECRET`. BCrypt password hashing (`BCryptPasswordEncoder`).
2. **Authorization (RBAC):**
   - `ROLE_ADMIN`: platform management, verification, moderation, market prices, all orders.
   - `ROLE_FARMER`: own farm profile, own products CRUD, own `SellerOrder` fulfillment & dispatch, own sales analytics.
   - `ROLE_BUYER`: cart, wishlist, addresses, checkout, own orders, own payments, verified-purchase reviews, product reports.
   - Strict ownership checks inside services (not just URL-level guards) so a farmer can **never** mutate another farmer's product/order, and a buyer can **never** read another buyer's private order/address/payment.
3. **Password Reset:** Cryptographically random token stored **hashed (SHA-256)** in `password_reset_tokens` with expiry (30 min) and single-use flag. In dev mode without SMTP, the reset link is logged server-side and clearly noted as dev/demo mode.
4. **Concurrency & Inventory Safety:**
   - `products.version` (`@Version` optimistic locking) + conditional stock checks inside `@Transactional` checkout.
   - Server-side calculation of item totals, subtotals, delivery charges, and grand totals — client-supplied prices/totals are **never** trusted.
   - Cancelling eligible orders (`PENDING`/`CONFIRMED`) atomically restores stock for affected items.
5. **Payment Safety:**
   - Never store card numbers, CVV, expiry, or banking credentials.
   - Clearly labeled **`ONLINE_SIMULATED`** demo gateway workflow + **`COD`** (Cash on Delivery). Payment provider interface allows plugging in Razorpay/Stripe test keys later.
6. **File Upload Hardening:**
   - Allowlist MIME types (`image/jpeg`, `image/png`, `image/webp`) and file extensions.
   - Enforce max size (e.g., 5 MB per image).
   - Generate UUID filenames; normalize path and verify it stays inside the configured upload root.
7. **Account Activation / Deactivation:**
   - Deactivated users (`active = false`) are blocked at login and rejected by JWT filter on subsequent requests.
8. **Data Honesty:**
   - Seeded market prices carry `is_sample_data = true` and `data_source = 'SAMPLE_DEMO'` with UI disclaimers.
   - Mock transport tracking carries `is_mock_logistics = true`.

---

## 5. Planned Repository Folder Structure

```text
d:\agriculuture\
├── docs\
│   ├── ARCHITECTURE.md
│   ├── DATABASE_DESIGN.md
│   └── API_SPECIFICATION.md            # (Milestone 2+)
├── database\
│   ├── schema.sql                      # Complete MySQL 8 DDL (23 tables)
│   └── seed.sql                        # Sample categories, users, products, orders, prices
├── backend\                            # Spring Boot Maven project
│   ├── pom.xml
│   ├── Dockerfile
│   └── src\
│       ├── main\
│       │   ├── java\com\agriconnect\
│       │   │   ├── AgriConnectApplication.java
│       │   │   ├── config\             # Security, CORS, OpenAPI, WebMvc, Upload config
│       │   │   ├── controller\         # Versioned REST controllers (/api/v1/**)
│       │   │   ├── dto\                # Request & Response DTOs by module
│       │   │   ├── entity\             # JPA entities + enums
│       │   │   ├── exception\          # Custom exceptions + GlobalExceptionHandler
│       │   │   ├── mapper\             # Entity <-> DTO mappers
│       │   │   ├── repository\         # Spring Data JPA repositories + specs
│       │   │   ├── security\           # JwtService, JwtAuthFilter, CustomUserDetails
│       │   │   ├── service\            # Business services & implementations
│       │   │   └── util\               # Order number generator, slugifier, validators
│       │   └── resources\
│       │       ├── application.yml
│       │       ├── application-dev.yml
│       │       ├── application-prod.yml
│       │       └── data.sql (optional / profile-gated)
│       └── test\
│           ├── java\com\agriconnect\   # Unit, Service, Security, Integration tests
│           └── resources\application-test.yml
├── frontend\                           # React + Vite + Tailwind CSS project
│   ├── package.json
│   ├── vite.config.js
│   ├── index.html
│   ├── .env.example
│   ├── Dockerfile
│   └── src\
│       ├── api\                        # Axios instance + modular API services
│       ├── components\                 # Navbar, Footer, Sidebar, ProductCard, Modals, Charts, ProtectedRoute
│       ├── context\                    # AuthContext, CartContext, NotificationContext, ToastContext
│       ├── layouts\                    # PublicLayout, DashboardLayout
│       ├── pages\                      # All 37 requested pages organized by role/module
│       ├── routes\                     # AppRoutes
│       └── utils\                      # Formatters, validators, constants
├── postman\
│   └── AgriConnect.postman_collection.json
├── docker-compose.yml
├── .env.example
├── .gitignore
└── README.md
```

---

## 6. Core Functional Module Coverage Matrix

| # | Module | Key Capabilities |
| --- | --- | --- |
| 1 | Authentication & Authorization | Register, Login, Logout, JWT, BCrypt, RBAC, Email/Phone validation, Forgot/Reset password, Profile, Activate/Deactivate |
| 2 | Farmer Management | Farm profile, state/district/village, verification status, dashboard, stock, sales history, revenue summary |
| 3 | Product Management | Full CRUD, images, category, variety, qty, unit, price, harvest date, grade, farming method, location, MOQ |
| 4 | Marketplace Discovery | Search, multi-filter (category/price/location/farmer/availability), sort, pagination, gallery, related items, cart/wishlist |
| 5 | Buyer Management | Profile, addresses, browsing, cart, wishlist, checkout, order history, cancellation rules, verified reviews |
| 6 | Cart & Order Management | Multi-farmer `Order` → `SellerOrder` → `OrderItem`, server-side totals, delivery charge, stock locking & restore |
| 7 | Payment Management | COD + clearly labeled `ONLINE_SIMULATED` checkout, payment verification, success/failure pages, payment history |
| 8 | Delivery & Logistics | Delivery assignment, mock transport partner, tracking number, status timeline, ETA, buyer tracking page |
| 9 | Market Price Info | Sample mandi prices, crop/district/state filter, comparison, Recharts price trends, admin CRUD |
| 10 | Reviews & Ratings | 1–5 star product/farmer ratings, verified purchase check, auto-recomputed averages, admin moderation |
| 11 | Notifications | DB-backed in-app notifications for orders, status, payments, delivery, stock/availability, verification |
| 12 | Admin Dashboard | KPIs, sales & category charts, farmer verification, user/product/order/review/report/price/category management |
| 13 | 37 Frontend Pages | Public, Auth, Buyer, Farmer, Admin, Info, Policy, and 404 pages |

---

## 7. High-Level REST API Blueprint (`/api/v1`)

| Domain | Base Path | Key Endpoints |
| --- | --- | --- |
| Auth | `/api/v1/auth` | `POST /register`, `/login`, `/logout`, `/forgot-password`, `/reset-password`, `GET /me` |
| Users & Addresses | `/api/v1/users` | `GET/PUT /profile`, `POST /profile/avatar`, `GET/POST/PUT/DELETE /addresses`, `PUT /addresses/{id}/default` |
| Farmers | `/api/v1/farmers` | `GET /` (public directory), `GET /{id}` (public profile), `GET/PUT /me/profile`, `GET /me/dashboard`, `GET /me/sales` |
| Categories | `/api/v1/categories` | `GET /` (public), `POST/PUT/DELETE /admin/**` |
| Products | `/api/v1/products` | `GET /` (search/filter/sort/page), `GET /{id}`, `GET /{id}/related`, `GET /farmer/me`, `POST /`, `PUT /{id}`, `DELETE /{id}`, `POST /{id}/images`, `DELETE /{id}/images/{imageId}` |
| Cart | `/api/v1/cart` | `GET /`, `POST /items`, `PUT /items/{itemId}`, `DELETE /items/{itemId}`, `DELETE /clear` |
| Wishlist | `/api/v1/wishlist` | `GET /`, `POST /items/{productId}`, `DELETE /items/{productId}` |
| Orders | `/api/v1/orders` | `POST /checkout`, `GET /my`, `GET /{id}`, `POST /{id}/cancel`, `GET /seller/me`, `GET /seller/{sellerOrderId}`, `PATCH /seller/{sellerOrderId}/status` |
| Payments | `/api/v1/payments` | `POST /orders/{orderId}/initiate`, `POST /{paymentId}/verify`, `GET /orders/{orderId}`, `GET /my` |
| Deliveries | `/api/v1/deliveries` | `GET /track/{trackingNumber}`, `GET /seller-order/{sellerOrderId}`, `POST /seller-order/{sellerOrderId}/assign`, `POST /{deliveryId}/events` |
| Market Prices | `/api/v1/market-prices` | `GET /`, `GET /compare`, `GET /trends`, `POST/PUT/DELETE /` (admin) |
| Reviews | `/api/v1/reviews` | `GET /product/{productId}`, `GET /farmer/{farmerId}`, `GET /my`, `POST /`, `DELETE /{id}` (owner/admin) |
| Reports | `/api/v1/reports` | `POST /products/{productId}`, `GET /` (admin), `PATCH /{id}` (admin) |
| Notifications | `/api/v1/notifications` | `GET /`, `GET /unread-count`, `PATCH /{id}/read`, `PATCH /read-all` |
| Admin | `/api/v1/admin` | `GET /dashboard`, `GET /users`, `PATCH /users/{id}/status`, `GET /farmers/pending`, `PATCH /farmers/{id}/verification`, `GET /products`, `PATCH /products/{id}/moderation`, `GET /orders`, `GET /reviews`, `PATCH /reviews/{id}/moderation`, `GET /contact-messages` |
| Contact | `/api/v1/contact` | `POST /` (public contact form submission) |

---

## 8. Environment Variables Plan

| Variable | Purpose |
| --- | --- |
| `DB_URL` | JDBC URL (`jdbc:mysql://localhost:3306/agriconnect_db?...`) |
| `DB_USERNAME` | MySQL username |
| `DB_PASSWORD` | MySQL password |
| `JWT_SECRET` | Base64-encoded 256-bit+ signing key |
| `JWT_EXPIRATION_MS` | Access token TTL (default `86400000` = 24h) |
| `UPLOAD_DIR` | Local upload directory (default `./uploads`) |
| `CORS_ALLOWED_ORIGINS` | Allowed frontend origins (e.g., `http://localhost:5173`) |
| `PAYMENT_MODE` | `SIMULATED` (default) or `TEST_GATEWAY` |
| `VITE_API_BASE_URL` | Frontend Axios base URL (`http://localhost:8080/api/v1`) |

---

## 9. Development Milestones

1. **Milestone 1 (Current):** Requirements, system architecture, ER diagram, normalized MySQL DDL (`schema.sql`), and seed data (`seed.sql`).
2. **Milestone 2:** Spring Boot backend scaffold, entities, enums, repositories, security/JWT, auth endpoints, global exception handling, Swagger config, and upload service.
3. **Milestone 3:** All remaining backend modules (farmers, categories, products, cart, wishlist, multi-farmer orders, payments, deliveries, market prices, reviews, reports, notifications, admin, contact).
4. **Milestone 4:** Backend automated tests (unit, service, security/RBAC, integration) + Postman collection verification.
5. **Milestone 5:** React + Vite + Tailwind frontend foundation, layouts, Axios/Auth/Cart contexts, and shared components.
6. **Milestone 6:** All 37 frontend pages wired to live Spring Boot APIs with full workflows, charts, validation, loading/empty/error states.
7. **Milestone 7:** End-to-end verification, bug fixes, UI polish, Docker/deployment configs, complete `README.md`, and final verification checklist.
