-- =====================================================================
-- Seed data. Some rows contain DELIBERATE data defects so the
-- data-quality checks (04_data_quality_checks.sql, test DB-04) have something to find:
--   order 5  : total <> item_total + tax
--   order 8  : item_total <> sum of its order items
--   order 11 : unit_price differs from the product price
--   order 14 : duplicate of order 13 (same user, date, total, items)
--   order 16 : placed by a locked user (locked_out_user)
--   order 18 : order with no items
-- =====================================================================

INSERT INTO products (id, name, price, category, active) VALUES
    (1, 'Sauce Labs Backpack',               29.99, 'Bags',        TRUE),
    (2, 'Sauce Labs Bike Light',              9.99, 'Accessories', TRUE),
    (3, 'Sauce Labs Bolt T-Shirt',           15.99, 'Clothing',    TRUE),
    (4, 'Sauce Labs Fleece Jacket',          49.99, 'Clothing',    TRUE),
    (5, 'Sauce Labs Onesie',                  7.99, 'Clothing',    TRUE),
    (6, 'Test.allTheThings() T-Shirt (Red)', 15.99, 'Clothing',    TRUE),
    (7, 'Sauce Labs Water Bottle',           12.49, 'Accessories', FALSE);  -- discontinued, not on the site

INSERT INTO users (id, username, user_type, locked) VALUES
    (1, 'standard_user',           'standard',    FALSE),
    (2, 'locked_out_user',         'locked',      TRUE),
    (3, 'problem_user',            'problem',     FALSE),
    (4, 'performance_glitch_user', 'performance', FALSE),
    (5, 'error_user',              'error',       FALSE),
    (6, 'visual_user',             'visual',      FALSE);

INSERT INTO orders (id, user_id, order_date, status, item_total, tax, total) VALUES
    (1, 1, '2026-11-01', 'DELIVERED', 29.99, 2.40, 32.39),
    (2, 1, '2026-11-01', 'DELIVERED', 27.97, 2.24, 30.21),
    (3, 3, '2026-11-02', 'DELIVERED', 49.99, 4.00, 53.99),
    (4, 4, '2026-11-02', 'SHIPPED', 31.98, 2.56, 34.54),
    (5, 1, '2026-11-03', 'SHIPPED', 39.98, 3.20, 48.18),
    (6, 5, '2026-11-03', 'DELIVERED', 23.97, 1.92, 25.89),
    (7, 6, '2026-11-04', 'PLACED', 79.98, 6.40, 86.38),
    (8, 3, '2026-11-04', 'DELIVERED', 41.98, 3.36, 45.34),
    (9, 1, '2026-11-05', 'CANCELLED', 15.99, 1.28, 17.27),
    (10, 4, '2026-11-05', 'DELIVERED', 33.97, 2.72, 36.69),
    (11, 5, '2026-11-06', 'SHIPPED', 29.99, 2.40, 32.39),
    (12, 6, '2026-11-06', 'DELIVERED', 99.98, 8.00, 107.98),
    (13, 1, '2026-11-07', 'PLACED', 17.98, 1.44, 19.42),
    (14, 1, '2026-11-07', 'PLACED', 17.98, 1.44, 19.42),
    (15, 3, '2026-11-08', 'DELIVERED', 75.97, 6.08, 82.05),
    (16, 2, '2026-11-08', 'PLACED', 15.99, 1.28, 17.27),
    (17, 4, '2026-11-09', 'SHIPPED', 65.97, 5.28, 71.25),
    (18, 6, '2026-11-09', 'PLACED', 9.99, 0.80, 10.79);

INSERT INTO order_items (id, order_id, product_id, qty, unit_price) VALUES
    (1, 1, 1, 1, 29.99),
    (2, 2, 2, 2, 9.99),
    (3, 2, 5, 1, 7.99),
    (4, 3, 4, 1, 49.99),
    (5, 4, 3, 1, 15.99),
    (6, 4, 6, 1, 15.99),
    (7, 5, 1, 1, 29.99),
    (8, 5, 2, 1, 9.99),
    (9, 6, 5, 3, 7.99),
    (10, 7, 4, 1, 49.99),
    (11, 7, 1, 1, 29.99),
    (12, 8, 3, 2, 15.99),
    (13, 9, 6, 1, 15.99),
    (14, 10, 2, 1, 9.99),
    (15, 10, 3, 1, 15.99),
    (16, 10, 5, 1, 7.99),
    (17, 11, 1, 1, 27.99),
    (18, 12, 4, 2, 49.99),
    (19, 13, 5, 1, 7.99),
    (20, 13, 2, 1, 9.99),
    (21, 14, 5, 1, 7.99),
    (22, 14, 2, 1, 9.99),
    (23, 15, 1, 2, 29.99),
    (24, 15, 6, 1, 15.99),
    (25, 16, 3, 1, 15.99),
    (26, 17, 4, 1, 49.99),
    (27, 17, 5, 2, 7.99);

-- Keep SERIAL sequences after the highest explicit id
SELECT setval('products_id_seq', (SELECT MAX(id) FROM products));
SELECT setval('users_id_seq', (SELECT MAX(id) FROM users));
SELECT setval('orders_id_seq', (SELECT MAX(id) FROM orders));
SELECT setval('order_items_id_seq', (SELECT MAX(id) FROM order_items));
