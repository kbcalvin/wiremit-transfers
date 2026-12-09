-- Task 1: Required SQL queries

-- Query A: Pending transfers older than one hour
-- Include customer and recipient names

SELECT
    t.id AS transfer_id,
    c.name AS customer_name,
    r.name AS recipient_name,
    t.amount,
    t.fee,
    t.total,
    t.status,
    t.created_at
FROM transfers AS t
         INNER JOIN customers AS c
                    ON t.customer_id = c.id
         INNER JOIN recipients AS r
                    ON t.recipient_id = r.id
WHERE t.status = 'PENDING'
  AND t.created_at < CURRENT_TIMESTAMP - INTERVAL '1 hour'
ORDER BY t.created_at ASC;


-- Query B: Total transfer amounts and fees per customer
-- for the current month, highest amount first

SELECT
    c.id AS customer_id,
    c.name AS customer_name,
    SUM(t.amount) AS total_amount,
    SUM(t.fee) AS total_fees
FROM customers AS c
         INNER JOIN transfers AS t
                    ON c.id = t.customer_id
WHERE t.created_at >= DATE_TRUNC('month', CURRENT_TIMESTAMP)
  AND t.created_at < DATE_TRUNC('month', CURRENT_TIMESTAMP)
    + INTERVAL '1 month'
GROUP BY c.id, c.name
ORDER BY total_amount DESC;


-- Query C: List customers who have never sent a transfer

SELECT
    c.id AS customer_id,
    c.name AS customer_name,
    c.email
FROM customers AS c
WHERE NOT EXISTS (
    SELECT 1
    FROM transfers AS t
    WHERE t.customer_id = c.id
)
ORDER BY c.id ASC;