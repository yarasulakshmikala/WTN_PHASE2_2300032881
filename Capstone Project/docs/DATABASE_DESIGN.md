# Agriculture Marketplace Platform — Database Design & ER Diagram

> **Database Engine:** MySQL 8.x (`InnoDB`, `utf8mb4_unicode_ci`)  
> **Database Name:** `agriconnect_db`  
> **DDL Script:** [schema.sql](file:///d:/agriculuture/database/schema.sql)  
> **Seed Script:** [seed.sql](file:///d:/agriculuture/database/seed.sql)  
> **Total Normalized Tables:** 23

---

## 1. Entity-Relationship Diagram (Mermaid)

```mermaid
erDiagram
    users ||--o{ password_reset_tokens : "has"
    users ||--o| farmer_profiles : "is_farmer"
    users ||--o| buyer_profiles : "is_buyer"
    users ||--o{ addresses : "owns"
    users ||--o| carts : "owns"
    users ||--o| wishlists : "owns"
    users ||--o{ orders : "places"
    users ||--o{ reviews : "writes"
    users ||--o{ notifications : "receives"
    users ||--o{ product_reports : "reports"

    farmer_profiles ||--o{ products : "lists"
    farmer_profiles ||--o{ seller_orders : "fulfills"
    farmer_profiles ||--o{ reviews : "rated_in"

    product_categories ||--o{ products : "categorizes"
    product_categories ||--o{ market_prices : "classifies"

    products ||--o{ product_images : "has_images"
    products ||--o{ cart_items : "in_cart"
    products ||--o{ wishlist_items : "in_wishlist"
    products ||--o{ order_items : "ordered_as"
    products ||--o{ reviews : "reviewed_in"
    products ||--o{ product_reports : "reported_in"

    carts ||--o{ cart_items : "contains"
    wishlists ||--o{ wishlist_items : "contains"

    orders ||--o{ seller_orders : "splits_into"
    orders ||--o{ order_items : "contains"
    orders ||--o{ payments : "paid_by"
    addresses ||--o{ orders : "shipping_ref"

    seller_orders ||--o{ order_items : "groups"
    seller_orders ||--o| deliveries : "shipped_via"

    deliveries ||--o{ delivery_tracking_events : "logs"
    order_items ||--o| reviews : "verified_by"
```

---

## 2. Table Catalog & Normalization Rationale

| # | Table | Purpose | Key Constraints & Indexes |
| --- | --- | --- | --- |
| 1 | `users` | Core auth identity for ADMIN, FARMER, BUYER | `UNIQUE(email)`, `UNIQUE(phone)`, `idx_users_role_active` |
| 2 | `password_reset_tokens` | Single-use hashed tokens for password reset | `UNIQUE(token_hash)`, FK `users(id)` |
| 3 | `farmer_profiles` | Farm metadata, location, verification status, cached rating/sales | `UNIQUE(user_id)`, `idx_farmer_location`, `idx_farmer_verification` |
| 4 | `buyer_profiles` | Buyer classification (consumer/retailer/wholesaler) | `UNIQUE(user_id)` |
| 5 | `addresses` | Multiple saved delivery addresses per user | FK `users(id)`, `idx_addresses_user` |
| 6 | `product_categories` | Controlled produce categories (Vegetables, Fruits, Grains, etc.) | `UNIQUE(name)`, `UNIQUE(slug)` |
| 7 | `products` | Produce listings with stock, unit, grade, farming method, MOQ, optimistic lock `version` | `UNIQUE(slug)`, `idx_products_filter`, `idx_products_price`, `idx_products_name` |
| 8 | `product_images` | Multi-image product gallery | FK `products(id) ON DELETE CASCADE` |
| 9 | `carts` | Persistent shopping cart per buyer | `UNIQUE(buyer_id)` |
| 10 | `cart_items` | Line items inside cart | `UNIQUE(cart_id, product_id)` |
| 11 | `wishlists` | Persistent wishlist per buyer | `UNIQUE(buyer_id)` |
| 12 | `wishlist_items` | Saved products inside wishlist | `UNIQUE(wishlist_id, product_id)` |
| 13 | `orders` | Master buyer order with immutable shipping snapshot & server-computed totals | `UNIQUE(order_number)`, `idx_orders_buyer`, `idx_orders_status` |
| 14 | `seller_orders` | **Farmer-wise suborder** enabling multi-farmer checkout & independent fulfillment | `UNIQUE(seller_order_number)`, `UNIQUE(order_id, farmer_id)`, `idx_seller_orders_farmer` |
| 15 | `order_items` | Purchased items with immutable price/name/unit snapshots | FK `orders`, `seller_orders`, `products`, `farmer_profiles` |
| 16 | `payments` | Payment attempt & ledger (never stores card/CVV data!) | `UNIQUE(transaction_reference)`, `idx_payments_order` |
| 17 | `deliveries` | Transport partner & tracking record per `seller_order` | `UNIQUE(seller_order_id)`, `UNIQUE(tracking_number)` |
| 18 | `delivery_tracking_events` | Chronological shipment timeline entries | FK `deliveries(id) ON DELETE CASCADE`, `idx_tracking_time` |
| 19 | `market_prices` | Sample/admin-managed mandi price records for comparison & trend charts | `idx_market_crop_date`, `idx_market_location` |
| 20 | `reviews` | Verified-purchase product & farmer reviews | `UNIQUE(buyer_id, order_item_id)`, `idx_reviews_product` |
| 21 | `notifications` | Database-backed in-app notifications with read state | `idx_notifications_user_read` |
| 22 | `product_reports` | User-submitted flags for admin moderation | `idx_reports_status` |
| 23 | `contact_messages` | Public "Contact Us" form submissions | `idx_contact_status` |

---

## 3. Key Modeling Decisions

### 3.1 Multi-Farmer Orders (`orders` → `seller_orders` → `order_items`)
When a buyer checks out with Tomatoes from Farmer A and Wheat from Farmer B:
- **1 master `orders` row** holds the unified order number (`ORD-YYYYMMDD-XXXX`), shipping address snapshot, payment link, and combined totals.
- **2 `seller_orders` rows** (one for Farmer A, one for Farmer B) allow each farmer to independently confirm, pack, ship, and attach delivery tracking without seeing or mutating the other farmer's items.
- Master `orders.overall_status` is derived deterministically from its child `seller_orders` (e.g., `DELIVERED` once all non-cancelled suborders are delivered; `CANCELLED` if all suborders are cancelled).

### 3.2 Immutable Order Snapshots
`orders` snapshots the shipping address and `order_items` snapshots `product_name_snapshot`, `crop_variety_snapshot`, `unit_snapshot`, and `unit_price_snapshot` at purchase time. Editing a product price or deleting a saved address later will **never** corrupt historical invoices.

### 3.3 Concurrency Protection
`products.version` enables Hibernate optimistic locking (`@Version`). Concurrent checkouts trying to buy the last available kilograms cannot oversell stock; the losing transaction rolls back cleanly with a `409 Conflict` / meaningful error message.

### 3.4 Decimal Precision
- Quantities: `DECIMAL(12,3)` (supports fractional kg like `1.500 kg` or `0.250 kg`).
- Monetary amounts: `DECIMAL(12,2)` (exact arithmetic, never floating-point rounding drift).

### 3.5 Verified Purchase Reviews
`reviews.order_item_id` references the delivered `order_items` record, and `UNIQUE(buyer_id, order_item_id)` prevents duplicate spam reviews for the same purchased item.
