WITH order_totals AS (
    SELECT o.id, o.customer_id, o.status, SUM(i.quantity * i.unit_price) AS total
    FROM orders o JOIN order_items i ON i.order_id = o.id
    GROUP BY o.id, o.customer_id, o.status
),
paid_totals AS (
    SELECT customer_id, SUM(total) AS amount
    FROM order_totals WHERE status = 'PAID'
    GROUP BY customer_id
)
SELECT c.name, COALESCE(p.amount, 0) AS paid_amount
FROM customers c LEFT JOIN paid_totals p ON p.customer_id = c.id ORDER BY c.id;
