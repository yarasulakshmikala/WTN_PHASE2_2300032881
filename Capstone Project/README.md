# AgriConnect — Agriculture Marketplace Platform

**Direct Farmer to Buyer Online Trading System**  
Full-stack web application built with **React + Vite + Tailwind CSS**, **Java 21 + Spring Boot 3.3.5 + Spring Security (JWT) + JPA/Hibernate**, and **MySQL**.

---

## Important Honesty & Demo Notices

- **Payments:** Online payments use a clearly labeled **`ONLINE_SIMULATED`** workflow (`is_simulated = true`) alongside **Cash on Delivery (COD)**. No card numbers, CVVs, or real banking credentials are ever stored, and no real money is processed.
- **Market Prices:** Seeded mandi prices are tagged **`SAMPLE_DEMO`** (`is_sample_data = true`) for demonstration and chart previews — they are **not** live official government market feeds.
- **Logistics Tracking:** Shipment assignment and tracking events use **mock logistics data** (`is_mock_logistics = true`).
- **Password Reset:** Without an SMTP server configured, `/api/v1/auth/forgot-password` logs the reset link server-side and returns a `demoResetToken` for local testing.

---

## Features & Modules

- **Auth & RBAC (`ADMIN`, `FARMER`, `BUYER`):** Registration, login, logout, JWT Bearer auth, BCrypt hashing, password reset (SHA-256 hashed single-use tokens), profile & avatar upload, account activation/deactivation.
- **Farmer Management:** Farm profile, state/district/village details, admin verification badge, dashboard KPIs, inventory management, incoming suborders, dispatch tracking, revenue summary.
- **Product Discovery & CRUD:** 7 agricultural categories, full CRUD (strictly ownership-checked), multi-image uploads (MIME/ext/size/path-traversal validated), search, category/price/location/farming-method/availability filters, sorting, pagination, related products.
- **Multi-Farmer Cart & Orders:** Persistent cart & wishlist, MOQ & stock validation, optimistic locking (`@Version`) against overselling, server-side subtotal & delivery fee calculation, automatic split into **farmer-wise `SellerOrder` suborders**, immutable order/price snapshots, cancellation with stock restoration.
- **Payments, Delivery & Notifications:** COD + simulated online payment verification/history, transport assignment + tracking timeline + public tracking lookup, database-backed in-app notifications.
- **Verified Reviews & Moderation:** Reviews strictly restricted to delivered purchases (`order_items`), auto-recomputed product/farmer average ratings, product reports, admin moderation for users/farmers/products/reviews/reports/market prices.
- **Admin Analytics Dashboard:** Live KPI cards, Recharts category bar chart, order status pie chart, recent orders & transactions, contact inbox.

---

## Architecture & Database Documentation

- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) — System architecture, security design, API blueprint, environment variables.
- [docs/DATABASE_DESIGN.md](docs/DATABASE_DESIGN.md) — Mermaid ER diagram and 23-table normalization guide.
- [database/schema.sql](database/schema.sql) — Complete MySQL 8/9 DDL.
- [database/seed.sql](database/seed.sql) — Categories and clearly flagged sample market prices.
- [postman/AgriConnect.postman_collection.json](postman/AgriConnect.postman_collection.json) — Ready-to-import Postman collection.

---

## Demo Credentials (Seeded by `DevDataSeeder` on `dev` profile)

Password for all demo accounts: **`Password@123`**

| Role | Email | Notes |
| --- | --- | --- |
| **Admin** | `admin@agriconnect.com` | Full platform & moderation access |
| **Farmer 1** | `farmer1@agriconnect.com` | Green Valley Organic Farm (Nashik, MH — Verified) |
| **Farmer 2** | `farmer2@agriconnect.com` | Golden Harvest Farms (Ludhiana, PB — Verified) |
| **Buyer 1** | `buyer@agriconnect.com` | Consumer account with saved address |
| **Buyer 2** | `retailer@agriconnect.com` | Retailer account (`FreshMart Grocers`) |

---

## Local Setup (Windows CMD)

### 1. Database (MySQL 8 / 9)
```cmd
"C:\Program Files\MySQL\MySQL Server 9.1\bin\mysql.exe" -u root -p < d:\agriculuture\database\schema.sql
"C:\Program Files\MySQL\MySQL Server 9.1\bin\mysql.exe" -u root -p < d:\agriculuture\database\seed.sql
```
*(Or execute both scripts inside MySQL Workbench.)*

### 2. Backend (Spring Boot)
Set your MySQL credentials via environment variables (copy [.env.example](.env.example) as reference):
```cmd
set DB_URL=jdbc:mysql://localhost:3306/agriconnect_db?useSSL=false^&allowPublicKeyRetrieval=true^&serverTimezone=UTC
set DB_USERNAME=root
set DB_PASSWORD=your_mysql_password
set SPRING_PROFILES_ACTIVE=dev

"C:\apache-maven-3.9.9\bin\mvn.cmd" -f d:\agriculuture\backend\pom.xml spring-boot:run
```
- API base URL: `http://localhost:8080/api/v1`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Health check: `http://localhost:8080/api/v1/health`

### 3. Frontend (React + Vite)
```cmd
cd d:\agriculuture\frontend
npm install
npm run dev
```
- App URL: `http://localhost:5173` (Vite proxies `/api` and `/uploads` to `http://localhost:8080`).

---

## Running Automated Tests

### Backend (JUnit 5 + MockMvc on H2 MySQL-mode)
```cmd
"C:\apache-maven-3.9.9\bin\mvn.cmd" -f d:\agriculuture\backend\pom.xml test
```
Latest verified result: **12/12 tests passed (0 failures, 0 errors)**.
- `UtilityUnitTest` (3 tests)
- `AuthIntegrationTest` (4 tests)
- `MarketplaceOrderSecurityIntegrationTest` (5 tests)

### Frontend Production Build
```cmd
cd d:\agriculuture\frontend
npm run build
```
Latest verified result: **2,270 modules transformed, built cleanly to `dist/`**.

---

## Docker Compose Deployment

1. Copy `.env.example` to `.env` and set strong values for `DB_PASSWORD` and `JWT_SECRET`.
2. Start all services:
```cmd
docker compose up --build -d
```
- Frontend (Nginx): `http://localhost:3000`
- Backend API: `http://localhost:8080/api/v1`
- MySQL: `localhost:3306`

---

## GitHub Upload Instructions

```cmd
cd d:\agriculuture
git init
git add .
git commit -m "Initial commit: AgriConnect full-stack agriculture marketplace"
git branch -M main
git remote add origin https://github.com/<your-username>/<your-repo>.git
git push -u origin main
```
*(Note: `.env`, `node_modules/`, `target/`, `dist/`, and `uploads/` are already excluded via `.gitignore`.)*

---

## Final Project Verification Checklist

- [x] Normalized MySQL schema (23 tables, FKs, unique constraints, indexes, checks) & ER diagram
- [x] Spring Boot 3.3.5 + Java 21 layered architecture (159 compiled source files)
- [x] JWT authentication, BCrypt password hashing, password reset, account activation/deactivation
- [x] RBAC & ownership isolation verified via automated MockMvc tests:
  - [x] Farmer cannot edit/delete another farmer's products (`403`)
  - [x] Buyer cannot view/cancel another buyer's private orders (`403`)
  - [x] Admin can access management dashboard & platform data (`200`)
  - [x] Unauthorized access blocked (`401`)
  - [x] Self-registration as `ADMIN` blocked (`403`)
- [x] MOQ & stock limits enforced; optimistic locking `@Version` configured on `Product`
- [x] Server-side order totals & multi-farmer `SellerOrder` splitting verified (`₹700 + ₹80 = ₹780`)
- [x] Order cancellation restores stock & sets payment to `REFUND_PENDING`
- [x] Clearly labeled `ONLINE_SIMULATED` payment workflow (no card/CVV stored)
- [x] Mock logistics tracking timeline & public tracking lookup
- [x] Verified-purchase review restriction tested (`400` before delivery)
- [x] Clearly labeled `SAMPLE_DEMO` market prices with Recharts trends
- [x] All 37 requested frontend pages implemented & production build verified (`vite build`)
- [x] Postman collection, Swagger/OpenAPI, Dockerfiles, Nginx config, `docker-compose.yml`, and `.env.example` included
- [ ] **Local runtime step for you:** Start your local MySQL server with your credentials, run the backend & frontend, and optionally capture screenshots for your portfolio/README
