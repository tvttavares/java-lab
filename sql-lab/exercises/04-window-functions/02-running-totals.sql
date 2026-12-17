WITH order_totals AS (
    SELECT o.id, o.customer_id, o.ordered_at, SUM(i.quantity * i.unit_price) AS total
    FROM orders o JOIN order_items i ON i.order_id = o.id
    GROUP BY o.id, o.customer_id, o.ordered_at
)
SELECT customer_id, id, ordered_at, total,
       LAG(total) OVER (PARTITION BY customer_id ORDER BY ordered_at, id) AS previous_total,
       LEAD(total) OVER (PARTITION BY customer_id ORDER BY ordered_at, id) AS next_total,
       SUM(total) OVER (PARTITION BY customer_id ORDER BY ordered_at, id
                        ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW) AS running_total,
       FIRST_VALUE(total) OVER (PARTITION BY customer_id ORDER BY ordered_at, id) AS first_total,
       LAST_VALUE(total) OVER (PARTITION BY customer_id ORDER BY ordered_at, id
                               ROWS BETWEEN UNBOUNDED PRECEDING AND UNBOUNDED FOLLOWING) AS last_total
FROM order_totals ORDER BY customer_id, ordered_at, id;
