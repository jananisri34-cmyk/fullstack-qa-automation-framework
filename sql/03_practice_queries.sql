-- =====================================================================
-- SQL practice queries on the qa_portfolio database
-- =====================================================================

-- Q1. Filter and sort: active products under $20, cheapest first
SELECT name, price
FROM products
WHERE active = TRUE AND price < 20
ORDER BY price ASC, name;

-- Q2. GROUP BY with LEFT JOIN: number of orders and money spent per user
--     (users with no orders still appear, with 0)
SELECT u.username,
       COUNT(o.id)                AS order_count,
       COALESCE(SUM(o.total), 0)  AS total_spent
FROM users u
LEFT JOIN orders o ON o.user_id = u.id
GROUP BY u.username
ORDER BY total_spent DESC;

-- Q3. Top 3 products by quantity sold
SELECT p.name, SUM(oi.qty) AS qty_sold
FROM order_items oi
JOIN products p ON p.id = oi.product_id
GROUP BY p.name
ORDER BY qty_sold DESC, p.name
LIMIT 3;

-- Q4. Users who never placed an order
SELECT u.username
FROM users u
WHERE NOT EXISTS (SELECT 1 FROM orders o WHERE o.user_id = u.id);

-- Q5. Second-highest product price
SELECT MAX(price) AS second_highest_price
FROM products
WHERE price < (SELECT MAX(price) FROM products);

-- Q6. HAVING: users with more than 2 orders
SELECT u.username, COUNT(*) AS order_count
FROM orders o
JOIN users u ON u.id = o.user_id
GROUP BY u.username
HAVING COUNT(*) > 2
ORDER BY order_count DESC;

-- Q7. Revenue per day (cancelled orders excluded)
SELECT order_date, SUM(total) AS revenue, COUNT(*) AS orders
FROM orders
WHERE status <> 'CANCELLED'
GROUP BY order_date
ORDER BY order_date;

-- Q8. CTE: average order value per user, then only users above the overall average
WITH user_avg AS (
    SELECT user_id, AVG(total) AS avg_order
    FROM orders
    GROUP BY user_id
)
SELECT u.username, ROUND(ua.avg_order, 2) AS avg_order
FROM user_avg ua
JOIN users u ON u.id = ua.user_id
WHERE ua.avg_order > (SELECT AVG(total) FROM orders)
ORDER BY avg_order DESC;

-- Q9. Window function: rank products by price inside each category
SELECT category, name, price,
       RANK() OVER (PARTITION BY category ORDER BY price DESC) AS price_rank
FROM products
ORDER BY category, price_rank;

-- Q10. Duplicate detection: same user, same date, same total
SELECT user_id, order_date, total, COUNT(*) AS copies, STRING_AGG(id::text, ',' ORDER BY id) AS order_ids
FROM orders
GROUP BY user_id, order_date, total
HAVING COUNT(*) > 1;
