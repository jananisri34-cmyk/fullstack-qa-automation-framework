-- =====================================================================
-- Data-quality checks. Each query returns the BAD rows (empty = healthy).
-- The "-- name:" lines are read by DataQualityTests (DB-04), which runs
-- each query and checks it finds exactly the defects seeded in 02_seed.sql.
-- Every query returns the problem order id in a column named order_id.
-- =====================================================================

-- name: total_mismatch
-- DQ1. Order total is not item_total + tax
SELECT id AS order_id, item_total, tax, total, item_total + tax AS expected_total
FROM orders
WHERE total <> item_total + tax
ORDER BY id;

-- name: item_total_mismatch
-- DQ2. Order item_total is not the sum of its order lines
SELECT o.id AS order_id, o.item_total, SUM(oi.qty * oi.unit_price) AS sum_of_items
FROM orders o
JOIN order_items oi ON oi.order_id = o.id
GROUP BY o.id, o.item_total
HAVING o.item_total <> SUM(oi.qty * oi.unit_price)
ORDER BY o.id;

-- name: unit_price_mismatch
-- DQ3. Line unit price differs from the product's catalog price
SELECT oi.order_id, oi.id AS order_item_id, p.name, oi.unit_price, p.price AS catalog_price
FROM order_items oi
JOIN products p ON p.id = oi.product_id
WHERE oi.unit_price <> p.price
ORDER BY oi.order_id;

-- name: locked_user_orders
-- DQ4. Orders placed by a locked user (should be impossible)
SELECT o.id AS order_id, u.username
FROM orders o
JOIN users u ON u.id = o.user_id
WHERE u.locked = TRUE
ORDER BY o.id;

-- name: orders_without_items
-- DQ5. Orphan orders: orders that have no order lines
SELECT o.id AS order_id, o.total
FROM orders o
LEFT JOIN order_items oi ON oi.order_id = o.id
WHERE oi.id IS NULL
ORDER BY o.id;

-- name: duplicate_orders
-- DQ6. Duplicate orders: same user, date and total as an earlier order (returns the later copy)
SELECT o.id AS order_id, o.user_id, o.order_date, o.total
FROM orders o
WHERE EXISTS (
    SELECT 1 FROM orders earlier
    WHERE earlier.user_id = o.user_id
      AND earlier.order_date = o.order_date
      AND earlier.total = o.total
      AND earlier.id < o.id
)
ORDER BY o.id;
