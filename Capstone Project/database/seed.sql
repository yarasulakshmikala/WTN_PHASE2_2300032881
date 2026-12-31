-- =====================================================================
-- Agriculture Marketplace Platform (AgriConnect)
-- Sample Seed Data (Demo Users, Categories, Products, Market Prices)
-- NOTE: All market prices are SAMPLE_DEMO records for demonstration only.
-- NOTE: In the Spring Boot backend (Milestone 2), a dev-only DataSeeder
--       also creates demo accounts with live BCryptPasswordEncoder hashes.
--       Demo password for all seeded accounts: Password@123
-- =====================================================================

USE agriconnect_db;

-- 1. Product Categories
INSERT INTO product_categories (name, slug, description, icon_name, active, display_order) VALUES
('Vegetables', 'vegetables', 'Fresh farm-picked seasonal vegetables directly from growers.', 'Carrot', TRUE, 1),
('Fruits', 'fruits', 'Naturally ripened orchard fruits sorted for freshness and grade.', 'Apple', TRUE, 2),
('Grains', 'grains', 'Whole grains including wheat, rice, millets, and maize.', 'Wheat', TRUE, 3),
('Pulses', 'pulses', 'High-protein lentils, chickpeas, moong, and tur dal.', 'Bean', TRUE, 4),
('Oilseeds', 'oilseeds', 'Groundnut, mustard, soybean, sesame, and sunflower seeds.', 'Droplet', TRUE, 5),
('Spices', 'spices', 'Aromatic whole and dried spices direct from spice estates.', 'Flame', TRUE, 6),
('Other Agricultural Produce', 'other-produce', 'Honey, jaggery, dry coconut, fodder, and allied farm goods.', 'Sprout', TRUE, 7)
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- 2. Sample Mandi Market Prices (Clearly flagged is_sample_data = TRUE)
INSERT INTO market_prices
    (crop_name, category_id, market_name, district, state, min_price, max_price, avg_price, unit, price_date, data_source, is_sample_data)
VALUES
('Tomato', (SELECT id FROM product_categories WHERE slug='vegetables'), 'Lasalgaon Mandi (Sample)', 'Nashik', 'Maharashtra', 1400.00, 2200.00, 1850.00, 'QUINTAL', DATE_SUB(CURDATE(), INTERVAL 6 DAY), 'SAMPLE_DEMO', TRUE),
('Tomato', (SELECT id FROM product_categories WHERE slug='vegetables'), 'Lasalgaon Mandi (Sample)', 'Nashik', 'Maharashtra', 1500.00, 2350.00, 1920.00, 'QUINTAL', DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'SAMPLE_DEMO', TRUE),
('Tomato', (SELECT id FROM product_categories WHERE slug='vegetables'), 'Lasalgaon Mandi (Sample)', 'Nashik', 'Maharashtra', 1600.00, 2500.00, 2050.00, 'QUINTAL', CURDATE(), 'SAMPLE_DEMO', TRUE),
('Onion',  (SELECT id FROM product_categories WHERE slug='vegetables'), 'Pimpalgaon Mandi (Sample)', 'Nashik', 'Maharashtra', 1800.00, 2700.00, 2250.00, 'QUINTAL', DATE_SUB(CURDATE(), INTERVAL 6 DAY), 'SAMPLE_DEMO', TRUE),
('Onion',  (SELECT id FROM product_categories WHERE slug='vegetables'), 'Pimpalgaon Mandi (Sample)', 'Nashik', 'Maharashtra', 1900.00, 2850.00, 2400.00, 'QUINTAL', CURDATE(), 'SAMPLE_DEMO', TRUE),
('Wheat',  (SELECT id FROM product_categories WHERE slug='grains'),     'Khanna Mandi (Sample)', 'Ludhiana', 'Punjab', 2275.00, 2550.00, 2420.00, 'QUINTAL', DATE_SUB(CURDATE(), INTERVAL 6 DAY), 'SAMPLE_DEMO', TRUE),
('Wheat',  (SELECT id FROM product_categories WHERE slug='grains'),     'Khanna Mandi (Sample)', 'Ludhiana', 'Punjab', 2300.00, 2600.00, 2465.00, 'QUINTAL', CURDATE(), 'SAMPLE_DEMO', TRUE),
('Basmati Rice', (SELECT id FROM product_categories WHERE slug='grains'), 'Karnal Mandi (Sample)', 'Karnal', 'Haryana', 3600.00, 4400.00, 4050.00, 'QUINTAL', CURDATE(), 'SAMPLE_DEMO', TRUE),
('Turmeric', (SELECT id FROM product_categories WHERE slug='spices'),   'Erode Mandi (Sample)', 'Erode', 'Tamil Nadu', 11200.00, 14500.00, 12900.00, 'QUINTAL', CURDATE(), 'SAMPLE_DEMO', TRUE),
('Chana (Chickpea)', (SELECT id FROM product_categories WHERE slug='pulses'), 'Indore Mandi (Sample)', 'Indore', 'Madhya Pradesh', 5400.00, 6200.00, 5820.00, 'QUINTAL', CURDATE(), 'SAMPLE_DEMO', TRUE),
('Groundnut', (SELECT id FROM product_categories WHERE slug='oilseeds'), 'Rajkot Mandi (Sample)', 'Rajkot', 'Gujarat', 5900.00, 6900.00, 6450.00, 'QUINTAL', CURDATE(), 'SAMPLE_DEMO', TRUE),
('Mango (Alphonso)', (SELECT id FROM product_categories WHERE slug='fruits'), 'Ratnagiri Market (Sample)', 'Ratnagiri', 'Maharashtra', 4500.00, 6800.00, 5600.00, 'QUINTAL', CURDATE(), 'SAMPLE_DEMO', TRUE);
