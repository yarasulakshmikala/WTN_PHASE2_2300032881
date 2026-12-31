-- =====================================================================
-- Agriculture Marketplace Platform (AgriConnect)
-- MySQL 8.x Normalized Schema (23 Tables)
-- Charset: utf8mb4 / Collation: utf8mb4_unicode_ci
-- =====================================================================

CREATE DATABASE IF NOT EXISTS agriconnect_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE agriconnect_db;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS contact_messages;
DROP TABLE IF EXISTS product_reports;
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS market_prices;
DROP TABLE IF EXISTS delivery_tracking_events;
DROP TABLE IF EXISTS deliveries;
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS seller_orders;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS wishlist_items;
DROP TABLE IF EXISTS wishlists;
DROP TABLE IF EXISTS cart_items;
DROP TABLE IF EXISTS carts;
DROP TABLE IF EXISTS product_images;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS product_categories;
DROP TABLE IF EXISTS addresses;
DROP TABLE IF EXISTS buyer_profiles;
DROP TABLE IF EXISTS farmer_profiles;
DROP TABLE IF EXISTS password_reset_tokens;
DROP TABLE IF EXISTS users;

SET FOREIGN_KEY_CHECKS = 1;

-- 1. USERS
CREATE TABLE users (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name       VARCHAR(120) NOT NULL,
    email           VARCHAR(160) NOT NULL,
    phone           VARCHAR(20)  NOT NULL,
    password_hash   VARCHAR(255) NOT NULL,
    role            ENUM('ADMIN', 'FARMER', 'BUYER') NOT NULL,
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    email_verified  BOOLEAN      NOT NULL DEFAULT FALSE,
    avatar_url      VARCHAR(500) NULL,
    created_at      DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at      DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT uq_users_phone UNIQUE (phone),
    INDEX idx_users_role_active (role, active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. PASSWORD RESET TOKENS
CREATE TABLE password_reset_tokens (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT       NOT NULL,
    token_hash  VARCHAR(128) NOT NULL,
    expires_at  DATETIME(6)  NOT NULL,
    used        BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_reset_token_hash UNIQUE (token_hash),
    CONSTRAINT fk_reset_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    INDEX idx_reset_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. FARMER PROFILES
CREATE TABLE farmer_profiles (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id             BIGINT        NOT NULL,
    farm_name           VARCHAR(150)  NOT NULL,
    description         TEXT          NULL,
    state               VARCHAR(100)  NOT NULL,
    district            VARCHAR(100)  NOT NULL,
    village             VARCHAR(100)  NOT NULL,
    address_line        VARCHAR(255)  NULL,
    pincode             VARCHAR(12)   NULL,
    contact_phone       VARCHAR(20)   NOT NULL,
    contact_email       VARCHAR(160)  NULL,
    profile_photo_url   VARCHAR(500)  NULL,
    verification_status ENUM('PENDING', 'VERIFIED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    verification_notes  VARCHAR(500)  NULL,
    verified_by         BIGINT        NULL,
    verified_at         DATETIME(6)   NULL,
    avg_rating          DECIMAL(3,2)  NOT NULL DEFAULT 0.00,
    total_reviews       INT           NOT NULL DEFAULT 0,
    total_sales         DECIMAL(14,2) NOT NULL DEFAULT 0.00,
    created_at          DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at          DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_farmer_user UNIQUE (user_id),
    CONSTRAINT fk_farmer_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_farmer_verified_by FOREIGN KEY (verified_by) REFERENCES users (id) ON DELETE SET NULL,
    INDEX idx_farmer_location (state, district),
    INDEX idx_farmer_verification (verification_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. BUYER PROFILES
CREATE TABLE buyer_profiles (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id            BIGINT       NOT NULL,
    buyer_type         ENUM('CONSUMER', 'RETAILER', 'WHOLESALER', 'OTHER') NOT NULL DEFAULT 'CONSUMER',
    business_name      VARCHAR(150) NULL,
    gst_number         VARCHAR(30)  NULL,
    preferred_location VARCHAR(150) NULL,
    created_at         DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at         DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_buyer_user UNIQUE (user_id),
    CONSTRAINT fk_buyer_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. ADDRESSES
CREATE TABLE addresses (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT       NOT NULL,
    label           VARCHAR(60)  NOT NULL DEFAULT 'Home',
    recipient_name  VARCHAR(120) NOT NULL,
    phone           VARCHAR(20)  NOT NULL,
    address_line1   VARCHAR(255) NOT NULL,
    address_line2   VARCHAR(255) NULL,
    village_or_city VARCHAR(100) NOT NULL,
    district        VARCHAR(100) NOT NULL,
    state           VARCHAR(100) NOT NULL,
    pincode         VARCHAR(12)  NOT NULL,
    is_default      BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at      DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at      DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_address_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    INDEX idx_addresses_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. PRODUCT CATEGORIES
CREATE TABLE product_categories (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(80)  NOT NULL,
    slug          VARCHAR(100) NOT NULL,
    description   VARCHAR(300) NULL,
    icon_name     VARCHAR(60)  NULL,
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    display_order INT          NOT NULL DEFAULT 0,
    created_at    DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at    DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_category_name UNIQUE (name),
    CONSTRAINT uq_category_slug UNIQUE (slug)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. PRODUCTS
CREATE TABLE products (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    farmer_id          BIGINT        NOT NULL,
    category_id        BIGINT        NOT NULL,
    name               VARCHAR(160)  NOT NULL,
    slug               VARCHAR(200)  NOT NULL,
    description        TEXT          NOT NULL,
    crop_variety       VARCHAR(120)  NULL,
    quantity_available DECIMAL(12,3) NOT NULL DEFAULT 0.000,
    unit               ENUM('KG', 'QUINTAL', 'TON', 'PIECE', 'BUNCH', 'LITER', 'DOZEN', 'BAG') NOT NULL DEFAULT 'KG',
    price_per_unit     DECIMAL(12,2) NOT NULL,
    min_order_quantity DECIMAL(12,3) NOT NULL DEFAULT 1.000,
    harvest_date       DATE          NULL,
    quality_grade      ENUM('A_PLUS', 'A', 'B', 'C', 'STANDARD', 'ORGANIC_CERTIFIED') NOT NULL DEFAULT 'STANDARD',
    farming_method     ENUM('ORGANIC', 'NATURAL', 'CONVENTIONAL', 'HYDROPONIC') NOT NULL DEFAULT 'CONVENTIONAL',
    state              VARCHAR(100)  NOT NULL,
    district           VARCHAR(100)  NOT NULL,
    village            VARCHAR(100)  NULL,
    available          BOOLEAN       NOT NULL DEFAULT TRUE,
    moderation_status  ENUM('ACTIVE', 'PENDING_REVIEW', 'HIDDEN', 'REJECTED') NOT NULL DEFAULT 'ACTIVE',
    moderation_notes   VARCHAR(500)  NULL,
    avg_rating         DECIMAL(3,2)  NOT NULL DEFAULT 0.00,
    total_reviews      INT           NOT NULL DEFAULT 0,
    total_sold         DECIMAL(12,3) NOT NULL DEFAULT 0.000,
    version            BIGINT        NOT NULL DEFAULT 0,
    created_at         DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at         DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_products_slug UNIQUE (slug),
    CONSTRAINT fk_product_farmer FOREIGN KEY (farmer_id) REFERENCES farmer_profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES product_categories (id),
    CONSTRAINT chk_product_price CHECK (price_per_unit > 0),
    CONSTRAINT chk_product_qty CHECK (quantity_available >= 0),
    CONSTRAINT chk_product_moq CHECK (min_order_quantity > 0),
    INDEX idx_products_filter (category_id, available, moderation_status),
    INDEX idx_products_farmer (farmer_id),
    INDEX idx_products_location (state, district),
    INDEX idx_products_price (price_per_unit),
    INDEX idx_products_name (name),
    INDEX idx_products_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. PRODUCT IMAGES
CREATE TABLE product_images (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id    BIGINT       NOT NULL,
    image_url     VARCHAR(500) NOT NULL,
    alt_text      VARCHAR(200) NULL,
    is_primary    BOOLEAN      NOT NULL DEFAULT FALSE,
    display_order INT          NOT NULL DEFAULT 0,
    created_at    DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_image_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE,
    INDEX idx_images_product (product_id, display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. CARTS
CREATE TABLE carts (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    buyer_id   BIGINT      NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_cart_buyer UNIQUE (buyer_id),
    CONSTRAINT fk_cart_buyer FOREIGN KEY (buyer_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 10. CART ITEMS
CREATE TABLE cart_items (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    cart_id    BIGINT        NOT NULL,
    product_id BIGINT        NOT NULL,
    quantity   DECIMAL(12,3) NOT NULL,
    added_at   DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_cart_product UNIQUE (cart_id, product_id),
    CONSTRAINT fk_cart_item_cart FOREIGN KEY (cart_id) REFERENCES carts (id) ON DELETE CASCADE,
    CONSTRAINT fk_cart_item_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE,
    CONSTRAINT chk_cart_qty CHECK (quantity > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 11. WISHLISTS
CREATE TABLE wishlists (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    buyer_id   BIGINT      NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_wishlist_buyer UNIQUE (buyer_id),
    CONSTRAINT fk_wishlist_buyer FOREIGN KEY (buyer_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 12. WISHLIST ITEMS
CREATE TABLE wishlist_items (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    wishlist_id BIGINT      NOT NULL,
    product_id  BIGINT      NOT NULL,
    added_at    DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_wishlist_product UNIQUE (wishlist_id, product_id),
    CONSTRAINT fk_wishlist_item_wishlist FOREIGN KEY (wishlist_id) REFERENCES wishlists (id) ON DELETE CASCADE,
    CONSTRAINT fk_wishlist_item_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 13. ORDERS (Master Buyer Order)
CREATE TABLE orders (
    id                      BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_number            VARCHAR(40)   NOT NULL,
    buyer_id                BIGINT        NOT NULL,
    delivery_address_id     BIGINT        NULL,
    shipping_recipient_name VARCHAR(120)  NOT NULL,
    shipping_phone          VARCHAR(20)   NOT NULL,
    shipping_address_line1  VARCHAR(255)  NOT NULL,
    shipping_address_line2  VARCHAR(255)  NULL,
    shipping_city_village   VARCHAR(100)  NOT NULL,
    shipping_district       VARCHAR(100)  NOT NULL,
    shipping_state          VARCHAR(100)  NOT NULL,
    shipping_pincode        VARCHAR(12)   NOT NULL,
    subtotal_amount         DECIMAL(12,2) NOT NULL,
    delivery_charge         DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    discount_amount         DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    total_amount            DECIMAL(12,2) NOT NULL,
    overall_status          ENUM('PENDING', 'CONFIRMED', 'PROCESSING', 'PACKED', 'SHIPPED', 'DELIVERED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    payment_method          ENUM('COD', 'ONLINE_SIMULATED') NOT NULL,
    payment_status          ENUM('UNPAID', 'PENDING', 'PAID', 'FAILED', 'REFUND_PENDING', 'REFUNDED') NOT NULL DEFAULT 'UNPAID',
    notes                   VARCHAR(500)  NULL,
    cancelled_reason        VARCHAR(500)  NULL,
    cancelled_at            DATETIME(6)   NULL,
    created_at              DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at              DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_order_number UNIQUE (order_number),
    CONSTRAINT fk_order_buyer FOREIGN KEY (buyer_id) REFERENCES users (id),
    CONSTRAINT fk_order_address FOREIGN KEY (delivery_address_id) REFERENCES addresses (id) ON DELETE SET NULL,
    INDEX idx_orders_buyer (buyer_id, created_at),
    INDEX idx_orders_status (overall_status),
    INDEX idx_orders_payment_status (payment_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 14. SELLER ORDERS (Farmer-wise Fulfillment Suborders)
CREATE TABLE seller_orders (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    seller_order_number VARCHAR(45)   NOT NULL,
    order_id            BIGINT        NOT NULL,
    farmer_id           BIGINT        NOT NULL,
    subtotal_amount     DECIMAL(12,2) NOT NULL,
    delivery_charge     DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    total_amount        DECIMAL(12,2) NOT NULL,
    status              ENUM('PENDING', 'CONFIRMED', 'PROCESSING', 'PACKED', 'SHIPPED', 'DELIVERED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    notes               VARCHAR(500)  NULL,
    cancelled_reason    VARCHAR(500)  NULL,
    cancelled_at        DATETIME(6)   NULL,
    created_at          DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at          DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_seller_order_number UNIQUE (seller_order_number),
    CONSTRAINT uq_order_farmer UNIQUE (order_id, farmer_id),
    CONSTRAINT fk_seller_order_master FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE CASCADE,
    CONSTRAINT fk_seller_order_farmer FOREIGN KEY (farmer_id) REFERENCES farmer_profiles (id),
    INDEX idx_seller_orders_farmer (farmer_id, status),
    INDEX idx_seller_orders_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 15. ORDER ITEMS (Immutable Snapshot at Purchase Time)
CREATE TABLE order_items (
    id                    BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id              BIGINT        NOT NULL,
    seller_order_id       BIGINT        NOT NULL,
    product_id            BIGINT        NOT NULL,
    farmer_id             BIGINT        NOT NULL,
    product_name_snapshot VARCHAR(160)  NOT NULL,
    crop_variety_snapshot VARCHAR(120)  NULL,
    unit_snapshot         VARCHAR(30)   NOT NULL,
    unit_price_snapshot   DECIMAL(12,2) NOT NULL,
    quantity              DECIMAL(12,3) NOT NULL,
    line_total            DECIMAL(12,2) NOT NULL,
    created_at            DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_oi_order FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE CASCADE,
    CONSTRAINT fk_oi_seller_order FOREIGN KEY (seller_order_id) REFERENCES seller_orders (id) ON DELETE CASCADE,
    CONSTRAINT fk_oi_product FOREIGN KEY (product_id) REFERENCES products (id),
    CONSTRAINT fk_oi_farmer FOREIGN KEY (farmer_id) REFERENCES farmer_profiles (id),
    INDEX idx_oi_order (order_id),
    INDEX idx_oi_seller_order (seller_order_id),
    INDEX idx_oi_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 16. PAYMENTS (No Card / CVV / Sensitive Credentials Stored)
CREATE TABLE payments (
    id                    BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id              BIGINT        NOT NULL,
    payment_method        ENUM('COD', 'ONLINE_SIMULATED') NOT NULL,
    provider              VARCHAR(50)   NOT NULL DEFAULT 'SIMULATED_GATEWAY',
    transaction_reference VARCHAR(100)  NOT NULL,
    gateway_order_id      VARCHAR(100)  NULL,
    amount                DECIMAL(12,2) NOT NULL,
    currency              VARCHAR(10)   NOT NULL DEFAULT 'INR',
    status                ENUM('UNPAID', 'PENDING', 'PAID', 'FAILED', 'REFUND_PENDING', 'REFUNDED') NOT NULL DEFAULT 'UNPAID',
    failure_reason        VARCHAR(300)  NULL,
    is_simulated          BOOLEAN       NOT NULL DEFAULT TRUE,
    raw_summary           VARCHAR(500)  NULL,
    paid_at               DATETIME(6)   NULL,
    refunded_at           DATETIME(6)   NULL,
    created_at            DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at            DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_payment_txn_ref UNIQUE (transaction_reference),
    CONSTRAINT fk_payment_order FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE CASCADE,
    INDEX idx_payments_order (order_id),
    INDEX idx_payments_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 17. DELIVERIES (Mock Logistics Ready)
CREATE TABLE deliveries (
    id                      BIGINT AUTO_INCREMENT PRIMARY KEY,
    seller_order_id         BIGINT       NOT NULL,
    transport_partner       VARCHAR(120) NULL,
    tracking_number         VARCHAR(80)  NULL,
    vehicle_number          VARCHAR(40)  NULL,
    driver_name             VARCHAR(100) NULL,
    driver_phone            VARCHAR(20)  NULL,
    status                  ENUM('PENDING_ASSIGNMENT', 'ASSIGNED', 'PICKED_UP', 'IN_TRANSIT', 'OUT_FOR_DELIVERY', 'DELIVERED', 'CANCELLED', 'FAILED') NOT NULL DEFAULT 'PENDING_ASSIGNMENT',
    estimated_delivery_date DATE         NULL,
    dispatched_at           DATETIME(6)  NULL,
    delivered_at            DATETIME(6)  NULL,
    current_location        VARCHAR(200) NULL,
    delivery_notes          VARCHAR(500) NULL,
    is_mock_logistics       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at              DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at              DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_delivery_seller_order UNIQUE (seller_order_id),
    CONSTRAINT uq_delivery_tracking UNIQUE (tracking_number),
    CONSTRAINT fk_delivery_seller_order FOREIGN KEY (seller_order_id) REFERENCES seller_orders (id) ON DELETE CASCADE,
    INDEX idx_delivery_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 18. DELIVERY TRACKING EVENTS
CREATE TABLE delivery_tracking_events (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    delivery_id BIGINT       NOT NULL,
    status      VARCHAR(50)  NOT NULL,
    location    VARCHAR(200) NOT NULL,
    description VARCHAR(400) NOT NULL,
    updated_by  BIGINT       NULL,
    event_time  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_dte_delivery FOREIGN KEY (delivery_id) REFERENCES deliveries (id) ON DELETE CASCADE,
    CONSTRAINT fk_dte_user FOREIGN KEY (updated_by) REFERENCES users (id) ON DELETE SET NULL,
    INDEX idx_dte_delivery_time (delivery_id, event_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 19. MARKET PRICES (Clearly Tagged Sample / Admin Data)
CREATE TABLE market_prices (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    crop_name      VARCHAR(120)  NOT NULL,
    category_id    BIGINT        NULL,
    market_name    VARCHAR(150)  NOT NULL,
    district       VARCHAR(100)  NOT NULL,
    state          VARCHAR(100)  NOT NULL,
    min_price      DECIMAL(12,2) NOT NULL,
    max_price      DECIMAL(12,2) NOT NULL,
    avg_price      DECIMAL(12,2) NOT NULL,
    unit           VARCHAR(30)   NOT NULL DEFAULT 'QUINTAL',
    price_date     DATE          NOT NULL,
    data_source    ENUM('SAMPLE_DEMO', 'ADMIN_ENTRY') NOT NULL DEFAULT 'SAMPLE_DEMO',
    is_sample_data BOOLEAN       NOT NULL DEFAULT TRUE,
    created_by     BIGINT        NULL,
    created_at     DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at     DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_mp_category FOREIGN KEY (category_id) REFERENCES product_categories (id) ON DELETE SET NULL,
    CONSTRAINT fk_mp_user FOREIGN KEY (created_by) REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT chk_mp_prices CHECK (min_price >= 0 AND max_price >= min_price AND avg_price >= min_price AND avg_price <= max_price),
    INDEX idx_mp_crop_date (crop_name, price_date),
    INDEX idx_mp_location (state, district)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 20. REVIEWS (Verified Purchase Enforced)
CREATE TABLE reviews (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id        BIGINT        NOT NULL,
    farmer_id         BIGINT        NOT NULL,
    buyer_id          BIGINT        NOT NULL,
    order_item_id     BIGINT        NOT NULL,
    rating            TINYINT       NOT NULL,
    title             VARCHAR(150)  NULL,
    comment           VARCHAR(1000) NOT NULL,
    verified_purchase BOOLEAN       NOT NULL DEFAULT TRUE,
    status            ENUM('VISIBLE', 'HIDDEN', 'REMOVED') NOT NULL DEFAULT 'VISIBLE',
    moderation_notes  VARCHAR(400)  NULL,
    created_at        DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at        DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_review_buyer_item UNIQUE (buyer_id, order_item_id),
    CONSTRAINT fk_review_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE,
    CONSTRAINT fk_review_farmer FOREIGN KEY (farmer_id) REFERENCES farmer_profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_review_buyer FOREIGN KEY (buyer_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_review_order_item FOREIGN KEY (order_item_id) REFERENCES order_items (id) ON DELETE CASCADE,
    CONSTRAINT chk_review_rating CHECK (rating BETWEEN 1 AND 5),
    INDEX idx_reviews_product_status (product_id, status),
    INDEX idx_reviews_farmer_status (farmer_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 21. NOTIFICATIONS
CREATE TABLE notifications (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id        BIGINT       NOT NULL,
    type           ENUM('ORDER_NEW', 'ORDER_CONFIRMED', 'ORDER_STATUS', 'PAYMENT_CONFIRMED', 'PAYMENT_FAILED', 'DELIVERY_UPDATE', 'PRODUCT_AVAILABILITY', 'FARMER_VERIFICATION', 'SYSTEM') NOT NULL,
    title          VARCHAR(160) NOT NULL,
    message        VARCHAR(600) NOT NULL,
    reference_type VARCHAR(50)  NULL,
    reference_id   BIGINT       NULL,
    is_read        BOOLEAN      NOT NULL DEFAULT FALSE,
    read_at        DATETIME(6)  NULL,
    created_at     DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_notif_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    INDEX idx_notif_user_read (user_id, is_read, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 22. PRODUCT REPORTS
CREATE TABLE product_reports (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id  BIGINT        NOT NULL,
    reporter_id BIGINT        NOT NULL,
    reason      VARCHAR(120)  NOT NULL,
    description VARCHAR(1000) NULL,
    status      ENUM('OPEN', 'REVIEWED', 'RESOLVED', 'DISMISSED') NOT NULL DEFAULT 'OPEN',
    admin_notes VARCHAR(500)  NULL,
    resolved_by BIGINT        NULL,
    resolved_at DATETIME(6)   NULL,
    created_at  DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at  DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_report_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE,
    CONSTRAINT fk_report_reporter FOREIGN KEY (reporter_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_report_resolved_by FOREIGN KEY (resolved_by) REFERENCES users (id) ON DELETE SET NULL,
    INDEX idx_reports_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 23. CONTACT MESSAGES
CREATE TABLE contact_messages (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(120) NOT NULL,
    email      VARCHAR(160) NOT NULL,
    phone      VARCHAR(20)  NULL,
    subject    VARCHAR(200) NOT NULL,
    message    TEXT         NOT NULL,
    status     ENUM('NEW', 'READ', 'RESOLVED') NOT NULL DEFAULT 'NEW',
    created_at DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    INDEX idx_contact_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
